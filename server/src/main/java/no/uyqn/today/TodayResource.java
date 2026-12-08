package no.uyqn.today;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.time.Clock;

@Path("today")
class TodayResource {
    private final Clock clock;

    TodayResource(Clock clock) {
        this.clock = clock;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public TodayResponse getToday() {
        return TodayResponse.of(clock);
    }
}
