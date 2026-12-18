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
@TestSecurity(user = TestAsBob.USER)
@OidcSecurity(claims = {@Claim(key = "sub", value = TestAsBob.SUB), @Claim(key = "name", value = TestAsBob.NAME)})
public @interface TestAsBob {
    String USER = "bob";
    String SUB = "9d0bb339-695f-4eef-9f80-d455cfb7263e";
    String NAME = "Bob Test";
}
