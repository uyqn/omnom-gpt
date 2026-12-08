package no.uyqn.today;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
class TodayResourceTest {
    @Test
    @DisplayName("GET /api/today returns a date matching pattern YYYY-MM-DD")
    void testTodayMatchesISOPattern() {
        given().when()
                .get("/api/today")
                .then()
                .statusCode(200)
                .and()
                .body("date", matchesPattern("\\d{4}-\\d{2}-\\d{2}"));
    }

    @Test
    @DisplayName("A foreign origin is not allowed to read the API")
    void foreignOriginCannotReadResponse() {
        given().header("Origin", "https://evil.example.com")
                .when()
                .get("/api/today")
                .then()
                .statusCode(200)
                .and()
                .header("Access-Control-Allow-Origin", nullValue());
    }
}
