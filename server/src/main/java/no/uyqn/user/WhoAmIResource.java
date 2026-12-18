package no.uyqn.user;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("whoami")
class WhoAmIResource {
    private final UserService userService;

    public WhoAmIResource(UserService userService) {
        this.userService = userService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public CurrentUser whoami() {
        return userService.currentUser();
    }
}
