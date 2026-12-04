package no.uyqn;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
class HealthApiTest {

    @Test
    @DisplayName("Readiness is up when the database is reachable")
    void databaseConnectionsHealthTest() {
                                               given().when()
                .get("/q/health/ready")
                .then()
                .statusCode(200)
                .and()
                .body("checks.find { it.name == 'Database connections health check' }.status", is("UP"));
    }
}
