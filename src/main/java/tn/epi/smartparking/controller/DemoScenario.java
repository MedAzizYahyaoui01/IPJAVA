package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.SensorEvent;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.AccessService;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.BillingService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.SensorService;
import tn.epi.smartparking.service.UserService;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Scripted scenario, started with --demo: plays workflows 6.1 and 6.2 of the report with fixed
 * times, without typing anything. A backup for the presentation.
 */
public class DemoScenario {

    private final ParkingService parkingService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final AccessService accessService;
    private final SensorService sensorService;
    private final BillingService billingService;
    private final AnalyticsService analyticsService;

    public DemoScenario(ParkingService parkingService, UserService userService, ReservationService reservationService,
                        AccessService accessService, SensorService sensorService,
                        BillingService billingService, AnalyticsService analyticsService) {
        this.parkingService = parkingService;
        this.userService = userService;
        this.reservationService = reservationService;
        this.accessService = accessService;
        this.sensorService = sensorService;
        this.billingService = billingService;
        this.analyticsService = analyticsService;
    }

    public void run() {
        LocalDateTime t = LocalDateTime.of(2026, 10, 26, 8, 30);
        System.out.println("=== SmartPark demo ===");
        ConsoleView.printLiveMap(parkingService.findAllSpots());

        System.out.println("\n[M1] A new driver registers with plate 456 TU 7890");
        User lina = userService.saveUser(new User(null, "Lina", "Haddad", "lina@mail.tn", "+216 22 333 444",
                "lina123", Role.DRIVER, Set.of("456 TU 7890")));
        System.out.println("  Account #" + lina.id() + " created for " + lina.fullName());

        System.out.println("\n[M4] She reserves L1-A-03 for 09:00-11:00");
        var r = reservationService.reserve(lina.email(), "456 TU 7890", "L1-A-03",
                t.withHour(9).withMinute(0), t.withHour(11).withMinute(0));
        System.out.println("  Reservation " + r.id() + " -> spot " + r.spotId());

        System.out.println("\n[M5] 08:55 known plate at entry -> barrier opens");
        var s1 = accessService.enter("456 TU 7890", t.withHour(8).withMinute(55));
        System.out.println("  Session " + s1.ticketId() + " (visitor=" + s1.visitor() + ")");
        sensorService.handle(new SensorEvent.CarDetected("L1-A-03", t.withHour(9)));

        System.out.println("\n[M5] 09:10 unknown plate -> visitor ticket");
        var s2 = accessService.enter("999 TU 1111", t.withHour(9).withMinute(10));
        System.out.println("  Ticket " + s2.ticketId() + " (visitor=" + s2.visitor() + ")");
        sensorService.handle(new SensorEvent.CarDetected("L1-B-04", t.withHour(9).withMinute(12)));

        System.out.println("\n[M3] Sensor fault on L2-A-05");
        sensorService.handle(new SensorEvent.SensorFault("L2-A-05", t.withHour(9).withMinute(30), "no signal"));

        System.out.println("\n[M2] 10:00 an agent repairs it and puts L2-A-05 back in service");
        System.out.println("  L2-A-05 is " + parkingService.putBackInService("L2-A-05").getStatus());

        System.out.println("\n[M5+M6] 11:40 visitor leaves -> fee, payment");
        var closed = accessService.exit("999 TU 1111", t.withHour(11).withMinute(40));
        sensorService.handle(new SensorEvent.CarLeft("L1-B-04", closed.exit()));
        System.out.println("  Stay 09:10-11:40, fee = " + closed.fee() + " TND");
        System.out.println("  " + billingService.pay(closed.fee(), new PaymentMethod.Cash(10)));

        ConsoleView.printLiveMap(parkingService.findAllSpots());
        System.out.printf("%n[M7] Occupancy now: %.0f %%, forecast at 9h: %.0f %%, revenue: %.2f TND%n",
                analyticsService.occupancyRate() * 100,
                analyticsService.forecast(9).orElse(0) * 100,
                billingService.totalRevenue());
    }
}
