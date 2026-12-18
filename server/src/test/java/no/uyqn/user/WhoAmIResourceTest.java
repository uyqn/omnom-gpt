package no.uyqn.user;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.oidc.Claim;
import io.quarkus.test.security.oidc.OidcSecurity;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import no.uyqn.TestAccessToken;
import no.uyqn.TestAsAlice;
import no.uyqn.TestAsEve;
import org.jboss.resteasy.reactive.RestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestHTTPEndpoint(WhoAmIResource.class)
class WhoAmIResourceTest {
    @Inject
    UserRepository userRepository;

    @BeforeEach
    @Transactional
    void setup() {
        userRepository.deleteAll();
    }

    @Test
    @TestAsAlice
    @DisplayName("An invited user asking who they are gets their own name back")
    void getReturnsInvitedUsersOwnName() {
        given().when().get().then().statusCode(200).and().body("name", is(TestAsAlice.NAME));
    }

    @Test
    @TestAsAlice
    @DisplayName("An invited user who puts a different user id in the request still gets their own name back")
    void getIgnoresUserIdInRequest() {
        given().queryParam("userId", "someone-else")
                .when()
                .get()
                .then()
                .statusCode(200)
                .and()
                .body("name", is(TestAsAlice.NAME));
    }

    @Test
    @TestAsAlice
    @DisplayName("After one call, exactly one row exists")
    void firstCallCreatesOneUser() {
        given().when().get().then().statusCode(200);
        var usersCount = userRepository.count();
        assertThat(usersCount).isEqualTo(1);
    }

    @Test
    @TestAsAlice
    @DisplayName("After one call, the caller's row exists with a creation time")
    void firstCallCreatesAUserWithSubAndCreationTime() {
        given().when().get().then().statusCode(200);
        var user = userRepository.findBySub(TestAsAlice.SUB);
        assertThat(user).map(User::getCreatedAt).isPresent();
    }

    @Test
    @TestAsAlice
    @DisplayName("Simultaneous first calls give one row")
    void simultaneousFirstCallsGiveOneRow() throws InterruptedException {
        var startTogether = new CountDownLatch(1);
        List<Future<Integer>> statusCodes = new ArrayList<>();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 10; i++) {
                statusCodes.add(executor.submit(() -> {
                    startTogether.await();
                    return given().when().get().then().statusCode(200).extract().statusCode();
                }));
            }
            startTogether.countDown();
        }
        assertThat(statusCodes).allSatisfy(future -> {
            assertThat(future.get()).isEqualTo(RestResponse.StatusCode.OK);
        });
        var userCounts = userRepository.count();
        assertThat(userCounts).isEqualTo(1);
    }

    @Test
    @TestAsAlice
    @DisplayName("Repeat calls persist only one row")
    void repeatCallsGiveOneRow() {
        given().when().get().then().statusCode(200);
        given().when().get().then().statusCode(200);

        var userCount = userRepository.count();
        assertThat(userCount).isEqualTo(1);
    }

    @Test
    @DisplayName("Two users calling the endpoint for the first time creates two different users")
    void twoUsersGetsTwoDifferentRowsInUsersTable() {
        var alice = TestAccessToken.forAlice();
        var bob = TestAccessToken.forBob();

        given().auth().oauth2(alice).when().get().then().statusCode(200);
        given().auth().oauth2(bob).when().get().then().statusCode(200);

        var usersCount = userRepository.count();
        assertThat(usersCount).isEqualTo(2);
    }

    @Test
    @TestSecurity(user = TestAsAlice.USER)
    @OidcSecurity(claims = @Claim(key = "sub", value = TestAsAlice.SUB))
    @DisplayName("A token without name returns 200 and an object with empty name with a user still being created")
    void tokenWithoutNameReturns200WithoutNameUserStillBeingCreated() {
        given().when().get().then().statusCode(200).and().body("name", is(""));
        var usersCount = userRepository.count();
        assertThat(usersCount).isEqualTo(1);
    }

    @Test
    @DisplayName("A request without token returns 401 and no user is created")
    void noToken401WithNoRowsCreated() {
        given().when().get().then().statusCode(401);

        var usersCount = userRepository.count();
        assertThat(usersCount).isZero();
    }

    @Test
    @TestAsEve
    @DisplayName("A request from someone not invited gets 403 and no user is created")
    void notInvitedToken403WithNoRowsCreated() {
        given().when().get().then().statusCode(403);
        var usersCount = userRepository.count();
        assertThat(usersCount).isZero();
    }
}
