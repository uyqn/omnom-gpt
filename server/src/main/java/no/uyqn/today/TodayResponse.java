package no.uyqn.today;

import java.time.Clock;
import java.time.LocalDate;

record TodayResponse(LocalDate date) {
    static TodayResponse of(Clock clock) {
        var now = LocalDate.now(clock);
        return new TodayResponse(now);
    }
}
