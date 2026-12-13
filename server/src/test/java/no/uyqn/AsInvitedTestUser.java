package no.uyqn;

import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.oidc.Claim;
import io.quarkus.test.security.oidc.OidcSecurity;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
@TestSecurity(user = AsInvitedTestUser.USER)
@OidcSecurity(
        claims = {
            @Claim(key = "sub", value = AsInvitedTestUser.SUB),
            @Claim(key = "name", value = AsInvitedTestUser.NAME)
        })
public @interface AsInvitedTestUser {
    String USER = "alice";
    String SUB = "invited-test-user";
    String NAME = "Alice";
}
