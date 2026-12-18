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
@TestSecurity(user = TestAsEve.USER)
@OidcSecurity(claims = {@Claim(key = "sub", value = TestAsEve.SUB), @Claim(key = "name", value = TestAsEve.NAME)})
public @interface TestAsEve {
    String USER = "eve";
    String SUB = "ccdc0ee2-7095-471c-a106-616c5f461bb3";
    String NAME = "Eve Test";
}
