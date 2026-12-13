package tn.epi.smartparking.repository;

import tn.epi.smartparking.model.Reservation;

import java.util.List;
import java.util.Optional;

/**
 * Storage of the active reservations. A reservation is deleted when it ends
 * (car arrived, cancelled or expired).
 */
public interface ReservationRepository {

    /** All active reservations, sorted by start time. */
    List<Reservation> findAll();

    Optional<Reservation> findById(Long id);

    List<Reservation> findByDriverEmail(String email);

    /** A plate has at most one active reservation. */
    Optional<Reservation> findByPlate(String plate);

    /** A spot has at most one active reservation. */
    Optional<Reservation> findBySpotId(String spotId);

    /** Gives the next id to a new reservation (id null). */
    Reservation save(Reservation reservation);

    void deleteById(Long id);
}
