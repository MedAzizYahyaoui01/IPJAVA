package tn.epi.smartparking.repository.impl;

import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.repository.ReservationRepository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps the reservations in memory. They are lost when the application stops.
 */
public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<Long, Reservation> reservationsById = new HashMap<>();
    private long nextId = 1;

    @Override
    public List<Reservation> findAll() {
        // A new list: the caller can delete reservations while it goes through this one
        return reservationsById.values().stream()
                .sorted(Comparator.comparing(Reservation::start))
                .toList();
    }

    @Override
    public Optional<Reservation> findById(Long id) {
        return Optional.ofNullable(reservationsById.get(id));
    }

    @Override
    public List<Reservation> findByDriverEmail(String email) {
        return findAll().stream()
                .filter(r -> r.driverEmail().equalsIgnoreCase(email))
                .toList();
    }

    @Override
    public Optional<Reservation> findByPlate(String plate) {
        return findAll().stream()
                .filter(r -> r.plate().equals(plate))
                .findFirst();
    }

    @Override
    public Optional<Reservation> findBySpotId(String spotId) {
        return findAll().stream()
                .filter(r -> r.spotId().equals(spotId))
                .findFirst();
    }

    @Override
    public Reservation save(Reservation reservation) {
        Reservation toSave = reservation.id() == null ? reservation.withId(nextId++) : reservation;
        reservationsById.put(toSave.id(), toSave);
        return toSave;
    }

    @Override
    public void deleteById(Long id) {
        reservationsById.remove(id);
    }
}
