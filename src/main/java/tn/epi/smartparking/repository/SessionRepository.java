package tn.epi.smartparking.repository;

import tn.epi.smartparking.model.ParkingSession;

import java.util.List;
import java.util.Optional;

/**
 * Storage of the parking sessions, active and closed (the closed ones are the history for M6/M7).
 */
public interface SessionRepository {

    /** All sessions, in the order they started. */
    List<ParkingSession> findAll();

    /** The open session of a plate: the car is inside. */
    Optional<ParkingSession.Active> findActiveByPlate(String plate);

    /** Saves a session; a session with the same ticket id is replaced (Active -> Closed). */
    ParkingSession save(ParkingSession session);
}
