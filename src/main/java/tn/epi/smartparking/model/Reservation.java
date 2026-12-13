package tn.epi.smartparking.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * M4 - A booking of one spot by one driver, from a start time (F4.2).
 * There is no end time: the driver pays for the time actually spent (M6).
 */
public record Reservation(Long id, String driverEmail, String plate, String spotId, LocalDateTime start) {

    /** The spot is held this long after the start time; the reminder is sent this long before (F4.2, F8.1). */
    public static final Duration GRACE_PERIOD = Duration.ofMinutes(15);

    public Reservation {
        if (driverEmail == null || spotId == null || start == null) {
            throw new IllegalArgumentException("Driver, spot and start time are required");
        }
        plate = User.normalizePlate(plate);
    }

    public Reservation withId(Long newId) {
        return new Reservation(newId, driverEmail, plate, spotId, start);
    }

    /** The spot is held for the driver until this time. */
    public LocalDateTime heldUntil() {
        return start.plus(GRACE_PERIOD);
    }

    /** True once the hold is over and the car did not come (F4.4). */
    public boolean isExpired(LocalDateTime now) {
        return now.isAfter(heldUntil());
    }

    /** True from 15 minutes before to 15 minutes after the start: the car is sent to its reserved spot (F5.1). */
    public boolean isInArrivalWindow(LocalDateTime now) {
        return !now.isBefore(start.minus(GRACE_PERIOD)) && !isExpired(now);
    }

    /** True in the 15 minutes before the start: the time to send the reminder (F8.1). */
    public boolean isStartingSoon(LocalDateTime now) {
        return !now.isBefore(start.minus(GRACE_PERIOD)) && now.isBefore(start);
    }
}
