package tn.epi.smartparking;

import tn.epi.smartparking.config.SampleData;
import tn.epi.smartparking.controller.AdminController;
import tn.epi.smartparking.controller.AgentController;
import tn.epi.smartparking.controller.DemoScenario;
import tn.epi.smartparking.controller.DriverController;
import tn.epi.smartparking.controller.MainController;
import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.Tariff;
import tn.epi.smartparking.repository.UserRepository;
import tn.epi.smartparking.repository.impl.InMemoryUserRepository;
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

import java.util.Scanner;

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

        // Repositories (in memory)
        UserRepository userRepository = new InMemoryUserRepository();

        // Services
        NotificationService notificationService = new NotificationServiceImpl();
        AnalyticsService analyticsService = new AnalyticsServiceImpl();
        UserService userService = new UserServiceImpl(userRepository);
        BillingService billingService = new BillingServiceImpl(Tariff.standard());
        ReservationService reservationService = new ReservationServiceImpl(lot, notificationService);
        AccessService accessService = new AccessServiceImpl(userService, reservationService, billingService);
        SensorService sensorService = new SensorServiceImpl(lot, notificationService, analyticsService);

        SampleData.load(userService);

        if (args.length > 0 && args[0].equals("--demo")) {
            new DemoScenario(lot, userService, reservationService, accessService,
                    sensorService, billingService, analyticsService).run();
            return;
        }

        // Controllers: one menu per actor, all reading the same keyboard
        Scanner scanner = new Scanner(System.in);
        DriverController driverController = new DriverController(scanner, userService);
        AgentController agentController = new AgentController(scanner, lot);
        AdminController adminController = new AdminController(scanner, lot, userService);
        MainController mainController = new MainController(scanner, lot, userService,
                driverController, agentController, adminController);

        System.out.println("Sample accounts: " + SampleData.ACCOUNTS);
        mainController.run();
    }
}
