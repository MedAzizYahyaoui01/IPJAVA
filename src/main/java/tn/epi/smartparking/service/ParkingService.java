package tn.epi.smartparking.service;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.SpotType;

import java.util.List;

/**
 * M2 - Service for the spots of the car park and their states.
 * Every change of state goes through this service, so the rules of section 6.3 are checked in one place.
 */
public interface ParkingService {

    /** All spots, sorted by level, zone and number (F3.2). */
    List<ParkingSpot> findAllSpots();

    /**
     * Returns the spot with this id. Lower case is accepted ("l1-a-03").
     *
     * @throws IllegalArgumentException if there is no such spot.
     */
    ParkingSpot findSpot(String spotId);

    /** Number of spots in a state. */
    long countSpots(SpotStatus status);

    /** The FREE spots of a type, or of every type when type is null (F4.1). */
    List<ParkingSpot> findFreeSpots(SpotType type);

    /**
     * Adds a new FREE spot (F2.2).
     *
     * @throws IllegalArgumentException if the values are wrong or the spot already exists.
     */
    ParkingSpot addSpot(int level, String zone, int number, SpotType type);

    /**
     * Removes a spot (F2.2). Only a FREE or OUT_OF_SERVICE spot can be removed.
     *
     * @throws IllegalArgumentException if there is no such spot.
     * @throws IllegalStateException    if a car is on it or it is reserved.
     */
    void removeSpot(String spotId);

    /**
     * Moves a spot to a new state: used by sensors (F3.1) and reservations (F4.2 to F4.4).
     *
     * @throws IllegalStateException if section 6.3 does not allow this move.
     */
    ParkingSpot changeStatus(String spotId, SpotStatus next);

    /**
     * An agent closes a spot (F2.4).
     *
     * @throws IllegalStateException if the spot is RESERVED: its reservation must be cancelled first,
     *                               so the driver is told.
     */
    ParkingSpot putOutOfService(String spotId);

    /**
     * An agent opens a closed spot again (F2.4).
     *
     * @throws IllegalStateException if the spot is not OUT_OF_SERVICE.
     */
    ParkingSpot putBackInService(String spotId);
}
