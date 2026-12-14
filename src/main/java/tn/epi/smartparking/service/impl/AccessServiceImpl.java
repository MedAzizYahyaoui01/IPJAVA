package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.Money;
import tn.epi.smartparking.model.ParkingSession;
import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.repository.SessionRepository;
import tn.epi.smartparking.service.AccessService;
import tn.epi.smartparking.service.BillingService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Default implementation of {@link AccessService}.
 */
public class AccessServiceImpl implements AccessService {

    private final SessionRepository sessionRepository;
    private final UserService userService;
    private final ReservationService reservationService;
    private final ParkingService parkingService;
    private final BillingService billingService;
    private final NotificationService notificationService;
    private int lastTicketNumber;

    public AccessServiceImpl(SessionRepository sessionRepository, UserService userService,
                             ReservationService reservationService, ParkingService parkingService,
                             BillingService billingService, NotificationService notificationService) {
        this.sessionRepository = sessionRepository;
        this.userService = userService;
        this.reservationService = reservationService;
        this.parkingService = parkingService;
        this.billingService = billingService;
        this.notificationService = notificationService;
    }

    @Override
    public ParkingSession.Active enter(String plate, LocalDateTime now) {
        String normalized = User.normalizePlate(plate);
        sessionRepository.findActiveByPlate(normalized).ifPresent(inside -> {
            throw new IllegalStateException("Plate " + normalized + " is already inside (ticket "
                    + inside.ticketId() + ")");
        });

        String spotId = chooseSpot(normalized, now);
        boolean known = userService.findUserByPlate(normalized).isPresent();     // "Plate known?" in 6.1
        lastTicketNumber++;
        String ticketId = (known ? "S" : "T") + lastTicketNumber;                // T = visitor ticket (F5.2)

        ParkingSession.Active session = new ParkingSession.Active(ticketId, normalized, spotId, now, !known);
        sessionRepository.save(session);
        return session;                                                          // the barrier opens
    }

    @Override
    public double computeExitFee(String plate, LocalDateTime now) {
        return billingService.computeFee(findCarInside(plate).entry(), now);
    }

    @Override
    public ParkingSession.Closed exit(String plate, PaymentMethod payment, LocalDateTime now) {
        ParkingSession.Active session = findCarInside(plate);
        double fee = billingService.computeFee(session.entry(), now);
        Optional<User> owner = userService.findUserByPlate(session.plate());

        // F6.2: only the owner of the plate can pay with their wallet (a visitor has none).
        // Record pattern in instanceof: test the type and read the email in one step
        if (payment instanceof PaymentMethod.Wallet(String email)
                && (owner.isEmpty() || !owner.get().email().equalsIgnoreCase(email))) {
            throw new IllegalArgumentException("Only the driver who owns plate " + session.plate()
                    + " can pay with the SmartPark wallet");
        }

        // Payment first: if it is refused, pay(...) throws and the session stays open (barrier closed)
        String paidBy = fee == 0 ? "nothing to pay (under " + billingService.getTariff().freeMinutes() + " minutes)"
                : billingService.pay(fee, payment);

        ParkingSession.Closed closed = session.close(now, fee, paidBy);
        sessionRepository.save(closed);                                          // replaces the Active one

        // F6.3: a registered driver also gets the invoice (by email in a real system)
        owner.ifPresent(driver -> notificationService.notifyDriver(driver.email(),
                "Invoice " + closed.ticketId() + ": " + Money.format(fee) + ", paid by " + paidBy));
        return closed;                                                           // the barrier opens
    }

    @Override
    public void openBarrierManually(User agent, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Please give a reason");
        }
        notificationService.alertAgents("Barrier opened manually by " + agent.fullName() + ": " + reason);
    }

    @Override
    public int vehiclesInside() {
        int count = 0;
        for (ParkingSession session : sessionRepository.findAll()) {
            if (session instanceof ParkingSession.Active) {
                count++;
            }
        }
        return count;
    }

    /** Its reserved spot if the car comes on time, otherwise the first free standard spot. */
    private String chooseSpot(String plate, LocalDateTime now) {
        Optional<Reservation> reservation = reservationService.findReservationForArrival(plate, now);
        if (reservation.isPresent()) {
            return reservation.get().spotId();
        }
        // Disabled, electric and motorbike spots are kept for the drivers who reserve them
        List<ParkingSpot> free = parkingService.findFreeSpots(SpotType.STANDARD);
        if (free.isEmpty()) {
            throw new IllegalStateException("Car park FULL: no free standard spot. The barrier stays closed.");
        }
        return free.get(0).getId();
    }

    private ParkingSession.Active findCarInside(String plate) {
        String normalized = User.normalizePlate(plate);
        return sessionRepository.findActiveByPlate(normalized)
                .orElseThrow(() -> new IllegalStateException("No car with plate " + normalized + " is inside"));
    }
}
