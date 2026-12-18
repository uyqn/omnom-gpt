package no.uyqn;

import io.quarkus.test.keycloak.client.KeycloakTestClient;

public final class TestAccessToken {
    private static final KeycloakTestClient KEYCLOAK_TEST_CLIENT = new KeycloakTestClient();
    private static final String USER_SECRET = "test";
    private static final String CLIENT_ID = "omnom-test";

    private TestAccessToken() {}

    public static String forAlice() {
        return KEYCLOAK_TEST_CLIENT.getAccessToken(TestAsAlice.USER, USER_SECRET, CLIENT_ID);
    }

    public static String forBob() {
        return KEYCLOAK_TEST_CLIENT.getAccessToken(TestAsBob.USER, USER_SECRET, CLIENT_ID);
    }
}
