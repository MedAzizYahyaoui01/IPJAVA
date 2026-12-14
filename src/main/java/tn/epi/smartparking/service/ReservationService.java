package tn.epi.smartparking.service;

import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * M4 - Service for reservations (workflow 6.2).
 * Rule: a reservation is active exactly while its spot is RESERVED.
 */
public interface ReservationService {

    /**
     * Reserves a free spot for one of the driver's plates (F4.2).
     * The spot becomes RESERVED and is held until 15 minutes after the start.
     *
     * @throws IllegalArgumentException if the spot does not exist, the plate is not the driver's,
     *                                  or the start is past or more than 24 hours ahead.
     * @throws IllegalStateException    if the spot is not free or the plate already has a reservation.
     */
    Reservation reserve(User driver, String plate, String spotId, LocalDateTime start, LocalDateTime now);

    /**
     * Cancels a reservation and frees its spot (F4.3). A driver can only cancel their own; an agent any.
     *
     * @throws IllegalArgumentException if the reservation does not exist or is another driver's.
     */
    void cancel(Long reservationId, User user);

    /** All active reservations, sorted by start time (for the agents). */
    List<Reservation> findAllReservations();

    /** The active reservations of one driver. */
    List<Reservation> findReservationsOf(String driverEmail);

    /**
     * At the entry barrier: the reservation of this plate, if the car arrives from 15 minutes before
     * to 15 minutes after its start (F5.1). A car that comes at another time gets a normal spot.
     */
    Optional<Reservation> findReservationForArrival(String plate, LocalDateTime now);

    /** A car parked on a RESERVED spot: its reservation is used, so it ends (called by the sensors). */
    void useReservationOn(String spotId);

    /** The spot of a reservation broke down: the reservation is cancelled and the driver told (F3.3). */
    void cancelReservationOn(String spotId, String reason);

    /** Scheduler, every minute: one reminder per reservation, in the 15 minutes before its start (F8.1). */
    void sendReminders(LocalDateTime now);

    /**
     * Scheduler, every minute: the reservations whose car did not come within 15 minutes of the start
     * expire, their spot becomes FREE and the driver is told (F4.4).
     *
     * @return how many reservations expired.
     */
    int expireOverdue(LocalDateTime now);
}
