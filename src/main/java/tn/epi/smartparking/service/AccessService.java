package tn.epi.smartparking.service;

import tn.epi.smartparking.model.ParkingSession;

import java.time.LocalDateTime;

/**
 * M5 - Service for the entry and exit barriers (workflow 6.1).
 */
public interface AccessService {

    /** The camera read a plate at the entry: opens a session, or a visitor ticket (F5.1, F5.2). */
    ParkingSession.Active enter(String plate, LocalDateTime now);

    /**
     * The camera read a plate at the exit: computes the fee and closes the session (F5.3, F6.1).
     *
     * @throws IllegalStateException if this plate has no open session.
     */
    ParkingSession.Closed exit(String plate, LocalDateTime now);

    /** Returns how many vehicles are inside. */
    int vehiclesInside();
}
