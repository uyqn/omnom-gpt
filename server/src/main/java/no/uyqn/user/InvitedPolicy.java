package no.uyqn.user;

import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.vertx.http.runtime.security.HttpSecurityPolicy;
import io.smallrye.mutiny.Uni;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
class InvitedPolicy implements HttpSecurityPolicy {
    @ConfigProperty(name = "users.invited")
    List<String> invitedUsers;

    @Override
    public Uni<CheckResult> checkPermission(
            RoutingContext request, Uni<SecurityIdentity> identity, AuthorizationRequestContext requestContext) {
        return identity.map(id -> {
            if (id.isAnonymous()) {
                return CheckResult.DENY;
            }
            var sub = id.getPrincipal(JsonWebToken.class).getSubject();
            var isInvited = invitedUsers.contains(sub);
            if (isInvited) {
                return CheckResult.PERMIT;
            }
            return CheckResult.DENY;
        });
    }

    @Override
    public String name() {
        return "invited";
    }
}
