package no.uyqn.today;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import no.uyqn.AsInvitedTestUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestHTTPEndpoint(TodayResource.class)
class TodayResourceTest {
    @Test
    @AsInvitedTestUser
    @DisplayName("GET /api/today returns a date matching pattern YYYY-MM-DD")
    void testTodayMatchesISOPattern() {
        given().when().get().then().statusCode(200).and().body("date", matchesPattern("\\d{4}-\\d{2}-\\d{2}"));
    }

    @Test
    @AsInvitedTestUser
    @DisplayName("A foreign origin is not allowed to read the API")
    void foreignOriginCannotReadResponse() {
        given().header("Origin", "https://evil.example.com")
                .when()
                .get()
                .then()
                .statusCode(200)
                .and()
                .header("Access-Control-Allow-Origin", nullValue());
    }
}
