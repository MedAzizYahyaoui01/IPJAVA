package tn.epi.smartparking.simulation;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * The time of the application. It starts at the real time, and only moves when we ask it to
 * (main menu "Advance time"), so a 15-minute rule can be shown in class without waiting.
 */
public class SimulatedClock {

    private LocalDateTime now;

    public SimulatedClock(LocalDateTime start) {
        this.now = start.truncatedTo(ChronoUnit.MINUTES);
    }

    public LocalDateTime now() {
        return now;
    }

    public void advanceMinutes(int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("Minutes must be more than 0");
        }
        now = now.plusMinutes(minutes);
    }
}
