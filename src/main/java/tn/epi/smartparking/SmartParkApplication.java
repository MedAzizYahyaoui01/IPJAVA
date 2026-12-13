package tn.epi.smartparking;

import tn.epi.smartparking.config.SampleData;
import tn.epi.smartparking.controller.AdminController;
import tn.epi.smartparking.controller.AgentController;
import tn.epi.smartparking.controller.DemoScenario;
import tn.epi.smartparking.controller.DriverController;
import tn.epi.smartparking.controller.MainController;
import tn.epi.smartparking.controller.SimulatorController;
import tn.epi.smartparking.model.Tariff;
import tn.epi.smartparking.repository.ReservationRepository;
import tn.epi.smartparking.repository.SessionRepository;
import tn.epi.smartparking.repository.SpotRepository;
import tn.epi.smartparking.repository.UserRepository;
import tn.epi.smartparking.repository.impl.InMemoryReservationRepository;
import tn.epi.smartparking.repository.impl.InMemorySessionRepository;
import tn.epi.smartparking.repository.impl.InMemorySpotRepository;
import tn.epi.smartparking.repository.impl.InMemoryUserRepository;
import tn.epi.smartparking.service.AccessService;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.BillingService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.SchedulerService;
import tn.epi.smartparking.service.SensorService;
import tn.epi.smartparking.service.UserService;
import tn.epi.smartparking.service.impl.AccessServiceImpl;
import tn.epi.smartparking.service.impl.AnalyticsServiceImpl;
import tn.epi.smartparking.service.impl.BillingServiceImpl;
import tn.epi.smartparking.service.impl.NotificationServiceImpl;
import tn.epi.smartparking.service.impl.ParkingServiceImpl;
import tn.epi.smartparking.service.impl.ReservationServiceImpl;
import tn.epi.smartparking.service.impl.SchedulerServiceImpl;
import tn.epi.smartparking.service.impl.SensorServiceImpl;
import tn.epi.smartparking.service.impl.UserServiceImpl;
import tn.epi.smartparking.simulation.SensorSimulator;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.time.LocalDateTime;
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
        boolean demo = args.length > 0 && args[0].equals("--demo");

        // The simulated clock: now, or the fixed morning of the demo
        SimulatedClock clock = new SimulatedClock(demo ? DemoScenario.START : LocalDateTime.now());

        // Repositories (in memory)
        UserRepository userRepository = new InMemoryUserRepository();
        SpotRepository spotRepository = new InMemorySpotRepository();
        ReservationRepository reservationRepository = new InMemoryReservationRepository();
        SessionRepository sessionRepository = new InMemorySessionRepository();

        // Services
        NotificationService notificationService = new NotificationServiceImpl(clock);
        ParkingService parkingService = new ParkingServiceImpl(spotRepository);
        AnalyticsService analyticsService = new AnalyticsServiceImpl(parkingService, sessionRepository);
        UserService userService = new UserServiceImpl(userRepository);
        BillingService billingService = new BillingServiceImpl(Tariff.standard());
        ReservationService reservationService = new ReservationServiceImpl(reservationRepository, parkingService,
                notificationService);
        AccessService accessService = new AccessServiceImpl(sessionRepository, userService, reservationService,
                parkingService, billingService, notificationService);
        SensorService sensorService = new SensorServiceImpl(parkingService, reservationService, notificationService,
                analyticsService);

        // Simulation: the scheduler driven by the clock, and the sensors
        SchedulerService schedulerService = new SchedulerServiceImpl(clock, reservationService, analyticsService);
        SensorSimulator sensorSimulator = new SensorSimulator(sensorService, clock);

        SampleData.load(userService, parkingService, analyticsService, clock.now().toLocalDate());

        if (demo) {
            new DemoScenario(clock, parkingService, userService, reservationService, accessService,
                    sensorService, billingService, analyticsService, notificationService).run();
            return;
        }

        // Controllers: one menu per actor, all reading the same keyboard
        Scanner scanner = new Scanner(System.in);
        DriverController driverController = new DriverController(scanner, userService, parkingService,
                reservationService, analyticsService, notificationService, clock);
        AgentController agentController = new AgentController(scanner, parkingService, reservationService,
                accessService, analyticsService, notificationService);
        AdminController adminController = new AdminController(scanner, parkingService, reservationService,
                accessService, analyticsService, notificationService, userService, billingService, clock);
        SimulatorController simulatorController = new SimulatorController(scanner, sensorSimulator,
                parkingService, clock);
        MainController mainController = new MainController(scanner,
                parkingService, userService, accessService,
                schedulerService, clock, sensorSimulator,
                driverController, agentController, adminController, simulatorController);

        System.out.println("Sample accounts: " + SampleData.ACCOUNTS);
        mainController.run();
    }
}
