package tn.epi.smartparking.repository.impl;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.repository.SpotRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Keeps the spots in memory. They are lost when the application stops.
 */
public class InMemorySpotRepository implements SpotRepository {

    // A TreeMap keeps its keys sorted, so the spots always come out as L1-A-01, L1-A-02, ..., L2-B-05
    private final Map<String, ParkingSpot> spotsById = new TreeMap<>();

    @Override
    public List<ParkingSpot> findAll() {
        return List.copyOf(spotsById.values());
    }

    @Override
    public Optional<ParkingSpot> findById(String id) {
        return Optional.ofNullable(spotsById.get(id));
    }

    @Override
    public ParkingSpot save(ParkingSpot spot) {
        spotsById.put(spot.getId(), spot);
        return spot;
    }

    @Override
    public void deleteById(String id) {
        spotsById.remove(id);
    }
}
