package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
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

    private final ParkingService parkingService;
    private final NotificationService notificationService;
    private final List<Reservation> active = new ArrayList<>();
    private final AtomicInteger counter = new AtomicInteger();

    public ReservationServiceImpl(ParkingService parkingService, NotificationService notificationService) {
        this.parkingService = parkingService;
        this.notificationService = notificationService;
    }

    @Override
    public Reservation reserve(String driverEmail, String plate, String spotId,
                               LocalDateTime start, LocalDateTime end) {
        ParkingSpot spot = parkingService.findSpot(spotId);
        if (!spot.isFree()) {
            throw new IllegalStateException("Spot " + spot.getId() + " is " + spot.getStatus());
        }
        Reservation r = new Reservation("R" + counter.incrementAndGet(), driverEmail, plate, spot.getId(),
                start, end);
        parkingService.changeStatus(spot.getId(), SpotStatus.RESERVED);
        active.add(r);
        notificationService.notifyDriver(driverEmail, "Spot %s reserved from %s".formatted(r.spotId(), start));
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
        // The spot may be OCCUPIED or OUT_OF_SERVICE by now: only a RESERVED spot goes back to FREE
        if (parkingService.findSpot(r.spotId()).getStatus() == SpotStatus.RESERVED) {
            parkingService.changeStatus(r.spotId(), SpotStatus.FREE);
        }
    }
}
