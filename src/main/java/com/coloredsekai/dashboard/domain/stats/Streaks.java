package com.coloredsekai.dashboard.domain.stats;

import java.time.LocalDate;
import java.util.Set;

// Runs of consecutive ticked days
public final class Streaks {

    private Streaks() {
    }

    // Run ending today, or yesterday while today is not ticked yet (the run is still alive)
    public static int current(Set<LocalDate> doneDays, LocalDate today) {
        LocalDate day = doneDays.contains(today) ? today : today.minusDays(1);
        int length = 0;
        while (doneDays.contains(day)) {
            length++;
            day = day.minusDays(1);
        }
        return length;
    }

    public static int best(Set<LocalDate> doneDays) {
        int best = 0;
        for (LocalDate day : doneDays) {
            if (!doneDays.contains(day.minusDays(1))) {
                int length = 1;
                while (doneDays.contains(day.plusDays(length))) {
                    length++;
                }
                best = Math.max(best, length);
            }
        }
        return best;
    }
}
