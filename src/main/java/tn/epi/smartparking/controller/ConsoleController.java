package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.SensorEvent;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.service.AccessService;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.BillingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.SensorService;
import tn.epi.smartparking.service.UserService;

import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.Set;

/**
 * Console controller: reads the user's choices, calls the services and prints the results.
 * In the MVC structure of the course this is the Controller; the console output is the View.
 */
public class ConsoleController {

    private final ParkingLot lot;
    private final UserService userService;
    private final ReservationService reservationService;
    private final AccessService accessService;
    private final SensorService sensorService;
    private final BillingService billingService;
    private final AnalyticsService analyticsService;

    public ConsoleController(ParkingLot lot, UserService userService, ReservationService reservationService,
                             AccessService accessService, SensorService sensorService,
                             BillingService billingService, AnalyticsService analyticsService) {
        this.lot = lot;
        this.userService = userService;
        this.reservationService = reservationService;
        this.accessService = accessService;
        this.sensorService = sensorService;
        this.billingService = billingService;
        this.analyticsService = analyticsService;
    }

    /** Plays workflows 6.1 and 6.2 from the project report, step by step. */
    public void demo() {
        LocalDateTime t = LocalDateTime.of(2026, 10, 26, 8, 30);
        System.out.println("=== SmartPark demo: " + lot.getName() + " ===");
        printMap();

        System.out.println("\n[M1] Driver registers with plate 123 TU 4567");
        userService.register("aziz@example.com", "secret", "Aziz", Set.of("123 TU 4567"));

        System.out.println("\n[M4] Driver reserves L1-A-03 for 09:00-11:00");
        var r = reservationService.reserve("aziz@example.com", "123 TU 4567", "L1-A-03",
                t.withHour(9).withMinute(0), t.withHour(11).withMinute(0));
        System.out.println("  Reservation " + r.id() + " -> spot " + r.spotId());

        System.out.println("\n[M5] 08:55 known plate at entry -> barrier opens");
        var s1 = accessService.enter("123 TU 4567", t.withHour(8).withMinute(55));
        System.out.println("  Session " + s1.ticketId() + " (visitor=" + s1.visitor() + ")");
        sensorService.handle(new SensorEvent.CarDetected("L1-A-03", t.withHour(9)));

        System.out.println("\n[M5] 09:10 unknown plate -> visitor ticket");
        var s2 = accessService.enter("999 TU 1111", t.withHour(9).withMinute(10));
        System.out.println("  Ticket " + s2.ticketId() + " (visitor=" + s2.visitor() + ")");
        sensorService.handle(new SensorEvent.CarDetected("L1-B-04", t.withHour(9).withMinute(12)));

        System.out.println("\n[M3] Sensor fault on L2-A-05");
        sensorService.handle(new SensorEvent.SensorFault("L2-A-05", t.withHour(9).withMinute(30), "no signal"));

        System.out.println("\n[M5+M6] 11:40 visitor leaves -> fee, payment");
        var closed = accessService.exit("999 TU 1111", t.withHour(11).withMinute(40));
        sensorService.handle(new SensorEvent.CarLeft("L1-B-04", closed.exit()));
        System.out.println("  Stay 09:10-11:40, fee = " + closed.fee() + " TND");
        System.out.println("  " + billingService.pay(closed.fee(), new PaymentMethod.Cash(10)));

        printMap();
        System.out.printf("%n[M7] Occupancy now: %.0f %%, forecast at 9h: %.0f %%, revenue: %.2f TND%n",
                analyticsService.occupancyRate(lot) * 100,
                analyticsService.forecast(9).orElse(0) * 100,
                billingService.totalRevenue());
    }

    /** Main menu loop. */
    public void menu() {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("""

                    ==== SmartPark ====
                    1. Live map (free spots)
                    2. Run demo scenario
                    0. Quit""");
            System.out.print("> ");
            if (!in.hasNextLine()) return;
            switch (in.nextLine().trim()) {
                case "1" -> printMap();
                case "2" -> demo();
                case "0" -> { return; }
                default -> System.out.println("Unknown choice");
            }
        }
    }

    private void printMap() {
        System.out.println("\nLive map:");
        lot.allSpots().forEach(s -> System.out.println("  " + s));
        System.out.printf("FREE %d | RESERVED %d | OCCUPIED %d | OUT_OF_SERVICE %d%n",
                lot.count(SpotStatus.FREE), lot.count(SpotStatus.RESERVED),
                lot.count(SpotStatus.OCCUPIED), lot.count(SpotStatus.OUT_OF_SERVICE));
    }
}
