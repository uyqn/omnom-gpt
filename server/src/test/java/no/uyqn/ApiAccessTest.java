package no.uyqn;

import static io.restassured.RestAssured.given;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.oidc.Claim;
import io.quarkus.test.security.oidc.OidcSecurity;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ApiAccessTest {
    @Test
    @DisplayName("Calling an endpoint with no token gets 401")
    void noTokenGets401() {
        given().when().get("/api/today").then().statusCode(401);
    }

    @Test
    @Disabled("checkpoint 3")
    @TestSecurity(user = "eve")
    @OidcSecurity(claims = {@Claim(key = "sub", value = "not-invited")})
    @DisplayName("A valid token but not invited gets 403")
    void notInvitedGets403() {
        given().when().get("/api/today").then().statusCode(403);
    }

    @Test
    @Disabled("checkpoint 3")
    @DisplayName("Wrong audience gets 401")
    void wrongAudienceGets401() {}
}
