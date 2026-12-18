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
@TestSecurity(user = TestAsAlice.USER)
@OidcSecurity(claims = {@Claim(key = "sub", value = TestAsAlice.SUB), @Claim(key = "name", value = TestAsAlice.NAME)})
public @interface TestAsAlice {
    String USER = "alice";
    String SUB = "162a64c5-e693-448a-8d38-92ce3864202b";
    String NAME = "Alice Test";
}
