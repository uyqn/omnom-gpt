package no.uyqn.user;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import no.uyqn.AsInvitedTestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestHTTPEndpoint(WhoAmIResource.class)
class WhoAmIResourceTest {
    @Test
    @AsInvitedTestUser
    @DisplayName("An invited user asking who they are gets their own name back")
    void getReturnsInvitedUsersOwnName() {
        given().when().get().then().statusCode(200).and().body("name", is(AsInvitedTestUser.NAME));
    }

    @Test
    @AsInvitedTestUser
    @DisplayName("An invited user who puts a different user id in the request still gets their own name back")
    void getIgnoresUserIdInRequest() {
        given().queryParam("userId", "someone-else")
                .when()
                .get()
                .then()
                .statusCode(200)
                .and()
                .body("name", is(AsInvitedTestUser.NAME));
    }
}
