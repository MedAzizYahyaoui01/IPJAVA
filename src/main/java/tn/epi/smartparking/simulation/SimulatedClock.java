package tn.epi.smartparking.simulation;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * The time of the application. It starts at the real time, and only moves when we ask it to
 * (step 4 adds "advance time"), so a 15-minute rule can be shown in class without waiting.
 */
public class SimulatedClock {

    private LocalDateTime now;

    public SimulatedClock(LocalDateTime start) {
        this.now = start.truncatedTo(ChronoUnit.MINUTES);
    }

    public LocalDateTime now() {
        return now;
    }
}
