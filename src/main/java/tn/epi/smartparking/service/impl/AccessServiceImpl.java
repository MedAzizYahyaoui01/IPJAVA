package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.ParkingSession;
import tn.epi.smartparking.service.AccessService;
import tn.epi.smartparking.service.BillingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.UserService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Default implementation of {@link AccessService}. Open sessions are kept in memory for now.
 */
public class AccessServiceImpl implements AccessService {

    private final UserService userService;
    private final ReservationService reservationService;
    private final BillingService billingService;
    private final Map<String, ParkingSession.Active> activeByPlate = new HashMap<>();
    private final AtomicInteger tickets = new AtomicInteger();

    public AccessServiceImpl(UserService userService, ReservationService reservationService,
                             BillingService billingService) {
        this.userService = userService;
        this.reservationService = reservationService;
        this.billingService = billingService;
    }

    @Override
    public ParkingSession.Active enter(String plate, LocalDateTime now) {
        reservationService.checkIn(plate);                                      // consume reservation if any
        boolean known = userService.findByPlate(plate).isPresent();             // "Plate known?"
        String ticket = (known ? "S" : "T") + tickets.incrementAndGet();        // T = visitor ticket (F5.2)
        var session = new ParkingSession.Active(ticket, plate, now, !known);
        activeByPlate.put(plate, session);
        return session;                                                          // barrier opens
    }

    @Override
    public ParkingSession.Closed exit(String plate, LocalDateTime now) {
        ParkingSession.Active s = activeByPlate.remove(plate);
        if (s == null) {
            throw new IllegalStateException("No active session for plate " + plate);
        }
        double fee = billingService.computeFee(s.entry(), now);
        return new ParkingSession.Closed(s.ticketId(), plate, s.entry(), now, fee);
    }

    @Override
    public int vehiclesInside() {
        return activeByPlate.size();
    }
}
