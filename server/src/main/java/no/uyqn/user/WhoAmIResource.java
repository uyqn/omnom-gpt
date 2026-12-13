package no.uyqn.user;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("whoami")
class WhoAmIResource {
    private final JsonWebToken jwt;

    public WhoAmIResource(JsonWebToken jwt) {
        this.jwt = jwt;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public UserResponse whoami() {
        var name = jwt.<String>claim("name").orElseThrow(() -> new IllegalStateException("Token has no name claim"));
        return new UserResponse(name);
    }
}
