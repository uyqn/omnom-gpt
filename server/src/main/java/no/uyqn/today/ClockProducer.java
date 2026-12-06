package no.uyqn.today;

import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import java.time.Clock;
import java.time.ZoneId;

class ClockProducer {
    @Produces
    @Singleton
    Clock clock() {
        var zoneId = ZoneId.of("Europe/Oslo");
        return Clock.system(zoneId);
    }
}
