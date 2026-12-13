package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ReservationService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Default implementation of {@link ReservationService}. Reservations are kept in memory for now.
 */
public class ReservationServiceImpl implements ReservationService {

    private final ParkingLot lot;
    private final NotificationService notificationService;
    private final List<Reservation> active = new ArrayList<>();
    private final AtomicInteger counter = new AtomicInteger();

    public ReservationServiceImpl(ParkingLot lot, NotificationService notificationService) {
        this.lot = lot;
        this.notificationService = notificationService;
    }

    @Override
    public Reservation reserve(String driverEmail, String plate, String spotId,
                               LocalDateTime start, LocalDateTime end) {
        ParkingSpot spot = lot.findSpot(spotId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown spot " + spotId));
        if (!spot.isFree()) {
            throw new IllegalStateException("Spot " + spotId + " is " + spot.getStatus());
        }
        Reservation r = new Reservation("R" + counter.incrementAndGet(), driverEmail, plate, spotId, start, end);
        spot.setStatus(SpotStatus.RESERVED);
        active.add(r);
        notificationService.notifyDriver(driverEmail, "Spot %s reserved from %s".formatted(spotId, start));
        return r;
    }

    @Override
    public void cancel(String reservationId) {
        findById(reservationId).ifPresent(this::release);
    }

    @Override
    public int expireOverdue(LocalDateTime now) {
        List<Reservation> overdue = active.stream().filter(r -> r.isExpired(now)).toList();
        overdue.forEach(r -> {
            release(r);
            notificationService.notifyDriver(r.driverEmail(), "Reservation " + r.id() + " expired (no-show)");
        });
        return overdue.size();
    }

    @Override
    public Optional<Reservation> checkIn(String plate) {
        Optional<Reservation> r = active.stream().filter(x -> x.plate().equals(plate)).findFirst();
        r.ifPresent(active::remove);
        return r;
    }

    @Override
    public List<Reservation> activeReservations() {
        return List.copyOf(active);
    }

    private Optional<Reservation> findById(String id) {
        return active.stream().filter(r -> r.id().equals(id)).findFirst();
    }

    private void release(Reservation r) {
        active.remove(r);
        lot.findSpot(r.spotId())
                .filter(s -> s.getStatus() == SpotStatus.RESERVED)
                .ifPresent(s -> s.setStatus(SpotStatus.FREE));
    }
}
