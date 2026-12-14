package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.repository.ReservationRepository;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Default implementation of {@link ReservationService}.
 */
public class ReservationServiceImpl implements ReservationService {

    /** A spot cannot be held for days: a reservation starts within the next 24 hours. */
    private static final Duration MAX_AHEAD = Duration.ofHours(24);

    private final ReservationRepository reservationRepository;
    private final ParkingService parkingService;
    private final NotificationService notificationService;
    private final Set<Long> remindedIds = new HashSet<>();     // reservations already reminded

    public ReservationServiceImpl(ReservationRepository reservationRepository, ParkingService parkingService,
                                  NotificationService notificationService) {
        this.reservationRepository = reservationRepository;
        this.parkingService = parkingService;
        this.notificationService = notificationService;
    }

    @Override
    public Reservation reserve(User driver, String plate, String spotId, LocalDateTime start, LocalDateTime now) {
        if (!driver.owns(plate)) {
            throw new IllegalArgumentException("Plate '" + plate + "' is not registered on your account");
        }
        if (start.isBefore(now)) {
            throw new IllegalArgumentException("The start time " + start.toLocalTime() + " is already past");
        }
        if (start.isAfter(now.plus(MAX_AHEAD))) {
            throw new IllegalArgumentException("You can reserve at most 24 hours ahead");
        }
        reservationRepository.findByPlate(User.normalizePlate(plate)).ifPresent(existing -> {
            throw new IllegalStateException("Plate " + existing.plate() + " already has reservation #"
                    + existing.id() + ". Cancel it first.");
        });
        ParkingSpot spot = parkingService.findSpot(spotId);
        if (!spot.isFree()) {
            throw new IllegalStateException("Spot " + spot.getId() + " is " + spot.getStatus()
                    + ". Please choose a free spot.");
        }

        Reservation saved = reservationRepository.save(
                new Reservation(null, driver.email(), plate, spot.getId(), start));
        parkingService.changeStatus(spot.getId(), SpotStatus.RESERVED);
        notificationService.notifyDriver(saved.driverEmail(), "Reservation #%d: spot %s at %s, held until %s"
                .formatted(saved.id(), saved.spotId(), saved.start().toLocalTime(), saved.heldUntil().toLocalTime()));
        return saved;
    }

    @Override
    public void cancel(Long reservationId, User user) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with id: " + reservationId));
        if (user.role() == Role.DRIVER && !reservation.driverEmail().equalsIgnoreCase(user.email())) {
            throw new IllegalArgumentException("You can only cancel your own reservations");
        }
        end(reservation, "Reservation #" + reservation.id() + " on spot " + reservation.spotId() + " is cancelled.");
    }

    @Override
    public List<Reservation> findAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public List<Reservation> findReservationsOf(String driverEmail) {
        return reservationRepository.findByDriverEmail(driverEmail);
    }

    @Override
    public Optional<Reservation> findReservationForArrival(String plate, LocalDateTime now) {
        return reservationRepository.findByPlate(User.normalizePlate(plate))
                .filter(reservation -> reservation.isInArrivalWindow(now));
    }

    @Override
    public void useReservationOn(String spotId) {
        // The spot is about to become OCCUPIED, so it stays as it is here
        reservationRepository.findBySpotId(spotId)
                .ifPresent(reservation -> reservationRepository.deleteById(reservation.id()));
    }

    @Override
    public void cancelReservationOn(String spotId, String reason) {
        reservationRepository.findBySpotId(spotId).ifPresent(reservation -> end(reservation,
                "Spot " + spotId + " is out of order (" + reason + "): reservation #" + reservation.id()
                        + " is cancelled. Please reserve another spot."));
    }

    @Override
    public void sendReminders(LocalDateTime now) {
        for (Reservation reservation : reservationRepository.findAll()) {
            // Set.add returns false when the id is already in the set: one reminder only
            if (reservation.isStartingSoon(now) && remindedIds.add(reservation.id())) {
                notificationService.notifyDriver(reservation.driverEmail(),
                        "Reminder: spot %s is waiting for you at %s (held until %s)".formatted(
                                reservation.spotId(), reservation.start().toLocalTime(),
                                reservation.heldUntil().toLocalTime()));
            }
        }
    }

    @Override
    public int expireOverdue(LocalDateTime now) {
        int expired = 0;
        for (Reservation reservation : reservationRepository.findAll()) {
            if (reservation.isExpired(now)) {
                end(reservation, "Reservation #%d expired: you did not arrive by %s. Spot %s is free again."
                        .formatted(reservation.id(), reservation.heldUntil().toLocalTime(), reservation.spotId()));
                expired++;
            }
        }
        return expired;
    }

    /** Ends a reservation that was not used: deletes it, frees its spot and tells the driver. */
    private void end(Reservation reservation, String message) {
        reservationRepository.deleteById(reservation.id());
        parkingService.changeStatus(reservation.spotId(), SpotStatus.FREE);
        notificationService.notifyDriver(reservation.driverEmail(), message);
    }
}
