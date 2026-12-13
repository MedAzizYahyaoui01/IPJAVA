package tn.epi.smartparking.service;

import tn.epi.smartparking.model.Reservation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * M4 - Service for reservations.
 */
public interface ReservationService {

    /**
     * Reserves a free spot for a driver (F4.2). The spot becomes RESERVED.
     *
     * @throws IllegalArgumentException if the spot does not exist.
     * @throws IllegalStateException    if the spot is not free.
     */
    Reservation reserve(String driverEmail, String plate, String spotId,
                        LocalDateTime start, LocalDateTime end);

    /** Cancels a reservation and frees its spot (F4.3). Does nothing if the id is unknown. */
    void cancel(String reservationId);

    /**
     * Expires the reservations whose driver did not come within 15 minutes of the start (F4.4).
     *
     * @return how many reservations expired.
     */
    int expireOverdue(LocalDateTime now);

    /** At the entry barrier: returns the reservation of this plate, if any, and uses it up (F5.1). */
    Optional<Reservation> checkIn(String plate);

    /** Returns the reservations that are not used, cancelled or expired yet. */
    List<Reservation> activeReservations();
}
