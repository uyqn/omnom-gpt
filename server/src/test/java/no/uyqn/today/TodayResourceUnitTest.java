package no.uyqn.today;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TodayResourceUnitTest {

    @Test
    @DisplayName("2026-12-31T23:30:00Z UTC is the next day in Oslo")
    void testTodayInOslo() {
        var clock = Clock.fixed(Instant.parse("2026-12-31T23:30:00Z"), ZoneId.of("Europe/Oslo"));
        var today = TodayResponse.of(clock);
        Assertions.assertThat(today.date()).isEqualTo("2027-01-01");
    }

    @Test
    @DisplayName("2026-12-31T22:30:00Z UTC is still the same day in Oslo")
    void testTodayInOsloSameDay() {
        var clock = Clock.fixed(Instant.parse("2026-12-31T22:30:00Z"), ZoneId.of("Europe/Oslo"));
        var today = TodayResponse.of(clock);
        Assertions.assertThat(today.date()).isEqualTo("2026-12-31");
    }
}
