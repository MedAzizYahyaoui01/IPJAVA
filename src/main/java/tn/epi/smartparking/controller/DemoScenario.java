package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.Money;
import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.SensorEvent;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.AccessService;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.BillingService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.SensorService;
import tn.epi.smartparking.service.UserService;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Scripted scenario, started with --demo: plays workflows 6.1 and 6.2 of the report on a fixed
 * morning, without typing anything. A backup for the presentation.
 */
public class DemoScenario {

    /** The simulated clock starts here in demo mode. */
    public static final LocalDateTime START = LocalDateTime.of(2026, 10, 26, 8, 30);

    private final SimulatedClock clock;
    private final ParkingService parkingService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final AccessService accessService;
    private final SensorService sensorService;
    private final BillingService billingService;
    private final AnalyticsService analyticsService;
    private final NotificationService notificationService;

    public DemoScenario(SimulatedClock clock, ParkingService parkingService, UserService userService,
                        ReservationService reservationService, AccessService accessService,
                        SensorService sensorService, BillingService billingService,
                        AnalyticsService analyticsService, NotificationService notificationService) {
        this.clock = clock;
        this.parkingService = parkingService;
        this.userService = userService;
        this.reservationService = reservationService;
        this.accessService = accessService;
        this.sensorService = sensorService;
        this.billingService = billingService;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
    }

    public void run() {
        System.out.println("=== SmartPark demo: " + START.toLocalDate() + " ===");
        ConsoleView.printLiveMap(parkingService.findAllSpots());

        System.out.println("\n[M1] A new driver registers with plate 456 TU 7890");
        User lina = userService.saveUser(new User(null, "Lina", "Haddad", "lina@mail.tn", "+216 22 333 444",
                "lina123", Role.DRIVER, Set.of("456 TU 7890")));
        System.out.println("  Account #" + lina.id() + " created for " + lina.fullName());

        System.out.println("\n[M4] 08:30 Lina reserves L1-A-03 for 09:00, Sami reserves L1-B-03 for 10:00");
        reservationService.reserve(lina, "456 TU 7890", "L1-A-03", START.toLocalDate().atTime(9, 0), at(8, 30));
        User sami = userService.findUserByPlate("123 TU 4567").orElseThrow();
        reservationService.reserve(sami, "123 TU 4567", "L1-B-03", START.toLocalDate().atTime(10, 0), at(8, 30));

        System.out.println("\n[Scheduler] 08:45 reminders");
        reservationService.sendReminders(at(8, 45));

        System.out.println("\n[M5] 08:55 her plate is read at the entry -> barrier opens");
        var s1 = accessService.enter("456 TU 7890", at(8, 55));
        System.out.println("  Session " + s1.ticketId() + ", sent to her reserved spot " + s1.spotId());
        System.out.println("[M3] 09:00 her car is detected on " + s1.spotId() + " -> her reservation is used");
        sensorService.handle(new SensorEvent.CarDetected(s1.spotId(), at(9, 0)));

        System.out.println("\n[M5] 09:10 unknown plate -> visitor ticket");
        var s2 = accessService.enter("999 TU 1111", at(9, 10));
        System.out.println("  Ticket " + s2.ticketId() + ", sent to the first free standard spot " + s2.spotId());
        sensorService.handle(new SensorEvent.CarDetected(s2.spotId(), at(9, 12)));
        System.out.println("[M5] 09:20 the camera reads the same plate at the entry again");
        try {
            accessService.enter("999 TU 1111", at(9, 20));
        } catch (IllegalStateException e) {
            System.out.println("  Refused: " + e.getMessage());
        }

        System.out.println("\n[M3] 09:30 sensor fault on L2-A-05");
        sensorService.handle(new SensorEvent.SensorFault("L2-A-05", at(9, 30), "no signal"));

        System.out.println("\n[Scheduler] 09:45 reminders");
        reservationService.sendReminders(at(9, 45));

        System.out.println("\n[M2] 10:00 an agent repairs it and puts L2-A-05 back in service");
        at(10, 0);
        System.out.println("  L2-A-05 is " + parkingService.putBackInService("L2-A-05").getStatus());

        System.out.println("\n[Scheduler] 10:16 Sami did not come: no-show");
        int expired = reservationService.expireOverdue(at(10, 16));
        System.out.println("  " + expired + " reservation expired, active now: " + reservationService.findAllReservations().size());

        System.out.println("\n[M5+M6] 11:40 the visitor leaves: fee, payment, then the barrier opens");
        LocalDateTime exitTime = at(11, 40);
        System.out.println("  Stay 09:10-11:40, fee = " + Money.format(accessService.computeExitFee("999 TU 1111", exitTime)));
        tryToExit("999 TU 1111", new PaymentMethod.Wallet("visitor@mail.tn"), exitTime);
        tryToExit("999 TU 1111", new PaymentMethod.Cash(2), exitTime);
        var closed = accessService.exit("999 TU 1111", new PaymentMethod.Cash(10), exitTime);
        System.out.println(closed.invoice());
        sensorService.handle(new SensorEvent.CarLeft(closed.spotId(), exitTime));

        System.out.println("\n[M5+M6] 11:50 Lina leaves and pays with her SmartPark wallet (2 peak hours)");
        var linaClosed = accessService.exit("456 TU 7890", new PaymentMethod.Wallet(lina.email()), at(11, 50));
        System.out.println("  Fee " + Money.format(linaClosed.fee()) + ", paid by " + linaClosed.paidBy());
        sensorService.handle(new SensorEvent.CarLeft(linaClosed.spotId(), linaClosed.exit()));

        System.out.println("\n[M6] Daily cap: 24 h cost " + Money.format(billingService.computeFee(START, START.plusHours(24)))
                + ", 25 h cost " + Money.format(billingService.computeFee(START, START.plusHours(25))));

        ConsoleView.printLiveMap(parkingService.findAllSpots());
        LocalDate today = START.toLocalDate();
        System.out.printf("%n[M7] Occupancy now: %.0f %%. Forecast at 9h: %.0f %% (history average), suggested price x%s%n",
                analyticsService.occupancyRate() * 100,
                analyticsService.forecast(9).orElse(0) * 100,
                analyticsService.suggestedMultiplier(9));
        System.out.println("     Revenue on " + today + ": " + Money.format(analyticsService.revenueBetween(today, today)));

        System.out.println("\n[M8] What the agents and Lina can read again from their menus");
        ConsoleView.printNotifications("Alerts for the agents", notificationService.findAgentAlerts());
        ConsoleView.printNotifications("Messages of " + lina.fullName(), notificationService.findMessagesOf(lina.email()));
    }

    /** Moves the simulated clock forward to hh:mm of the demo day, and returns that time. */
    private LocalDateTime at(int hour, int minute) {
        LocalDateTime target = START.toLocalDate().atTime(hour, minute);
        long minutes = Duration.between(clock.now(), target).toMinutes();
        if (minutes > 0) {
            clock.advanceMinutes((int) minutes);
        }
        return clock.now();
    }

    /** An exit whose payment is refused: the barrier stays closed. */
    private void tryToExit(String plate, PaymentMethod payment, LocalDateTime exitTime) {
        try {
            accessService.exit(plate, payment, exitTime);
        } catch (IllegalArgumentException e) {
            System.out.println("  Refused: " + e.getMessage() + " -> the barrier stays closed");
        }
    }
}
