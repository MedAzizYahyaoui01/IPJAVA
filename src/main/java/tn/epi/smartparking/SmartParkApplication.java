package tn.epi.smartparking;

import tn.epi.smartparking.controller.ConsoleController;
import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.Tariff;
import tn.epi.smartparking.service.AccessService;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.BillingService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.SensorService;
import tn.epi.smartparking.service.UserService;
import tn.epi.smartparking.service.impl.AccessServiceImpl;
import tn.epi.smartparking.service.impl.AnalyticsServiceImpl;
import tn.epi.smartparking.service.impl.BillingServiceImpl;
import tn.epi.smartparking.service.impl.NotificationServiceImpl;
import tn.epi.smartparking.service.impl.ReservationServiceImpl;
import tn.epi.smartparking.service.impl.SensorServiceImpl;
import tn.epi.smartparking.service.impl.UserServiceImpl;

/**
 * SmartPark - entry point.
 * Without Spring, the objects are created here and given to each other through their
 * constructors (dependency injection by hand). Each one only knows the interfaces of the others.
 * <p>
 * Run:  mvnw compile exec:java                        (interactive menu)
 *       mvnw compile exec:java -Dexec.args="--demo"   (scripted scenario)
 */
public class SmartParkApplication {

    public static void main(String[] args) {
        ParkingLot lot = ParkingLot.demo();

        NotificationService notificationService = new NotificationServiceImpl();
        AnalyticsService analyticsService = new AnalyticsServiceImpl();
        UserService userService = new UserServiceImpl();
        BillingService billingService = new BillingServiceImpl(Tariff.standard());
        ReservationService reservationService = new ReservationServiceImpl(lot, notificationService);
        AccessService accessService = new AccessServiceImpl(userService, reservationService, billingService);
        SensorService sensorService = new SensorServiceImpl(lot, notificationService, analyticsService);

        ConsoleController console = new ConsoleController(lot, userService, reservationService,
                accessService, sensorService, billingService, analyticsService);

        if (args.length > 0 && args[0].equals("--demo")) {
            console.demo();
        } else {
            console.menu();
        }
    }
}
