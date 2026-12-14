package tn.epi.smartparking.repository;

import tn.epi.smartparking.model.ParkingSpot;

import java.util.List;
import java.util.Optional;

/**
 * Storage of the parking spots. The services only know this interface,
 * so the in-memory version could be replaced by a database one.
 */
public interface SpotRepository {

    /** All spots, sorted by id: level, then zone, then number. */
    List<ParkingSpot> findAll();

    Optional<ParkingSpot> findById(String id);

    ParkingSpot save(ParkingSpot spot);

    void deleteById(String id);
}
