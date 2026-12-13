package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.Money;
import tn.epi.smartparking.model.ParkingSession;
import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.AccessService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.SchedulerService;
import tn.epi.smartparking.service.UserService;
import tn.epi.smartparking.simulation.SensorSimulator;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.util.Scanner;
import java.util.Set;

/**
 * Main menu, before login: what anyone at the car park can do, plus the barriers and the simulation.
 */
public class MainController extends MenuController {

    private final ParkingService parkingService;
    private final UserService userService;
    private final AccessService accessService;
    private final SchedulerService schedulerService;
    private final SimulatedClock clock;
    private final SensorSimulator sensorSimulator;
    private final DriverController driverController;
    private final AgentController agentController;
    private final AdminController adminController;
    private final SimulatorController simulatorController;

    public MainController(Scanner scanner,
                          ParkingService parkingService, UserService userService, AccessService accessService,
                          SchedulerService schedulerService, SimulatedClock clock, SensorSimulator sensorSimulator,
                          DriverController driverController, AgentController agentController,
                          AdminController adminController, SimulatorController simulatorController) {
        super(scanner);
        this.parkingService = parkingService;
        this.userService = userService;
        this.accessService = accessService;
        this.schedulerService = schedulerService;
        this.clock = clock;
        this.sensorSimulator = sensorSimulator;
        this.driverController = driverController;
        this.agentController = agentController;
        this.adminController = adminController;
        this.simulatorController = simulatorController;
    }

    /** Runs the application until the user quits. */
    public void run() {
        loop();
        System.out.println("Bye.");
    }

    @Override
    protected void printMenu() {
        System.out.println("""

                ==== SmartPark (%s %s) ====
                1. Live map
                2. Entry barrier (a car arrives)
                3. Exit barrier (a car leaves)
                4. Register as a driver
                5. Log in
                6. Sensor simulator
                7. Advance time
                0. Quit""".formatted(clock.now().toLocalDate(), clock.now().toLocalTime()));
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "1" -> ConsoleView.printLiveMap(parkingService.findAllSpots());
            case "2" -> entryBarrier();
            case "3" -> exitBarrier();
            case "4" -> register();
            case "5" -> logIn();
            case "6" -> simulatorController.run();
            case "7" -> advanceTime();
            default -> {
                return false;
            }
        }
        return true;
    }

    // F5.1, F5.2 The camera reads the plate at the entry
    private void entryBarrier() {
        String plate = readLine("Plate read by the camera: ");
        ParkingSession.Active session = accessService.enter(plate, clock.now());
        if (session.visitor()) {
            System.out.println("Unknown plate: visitor ticket " + session.ticketId() + ". Keep it to pay at the exit.");
        } else {
            System.out.println("Welcome! Session " + session.ticketId() + ".");
        }
        System.out.println("Barrier opens. Please park on spot " + session.spotId() + ".");

        sensorSimulator.carArrives(session.spotId());      // simulation: the car parks, its sensor sees it
        System.out.println("(simulator) The car is parked on " + session.spotId() + ".");
    }

    // F5.3 The camera reads the plate at the exit: pay, then the barrier opens
    private void exitBarrier() {
        String plate = readLine("Plate read by the camera: ");
        double fee = accessService.computeExitFee(plate, clock.now());
        PaymentMethod payment = null;
        if (fee > 0) {
            System.out.println("Fee: " + Money.format(fee));
            payment = readPayment(plate);
        }
        ParkingSession.Closed closed = accessService.exit(plate, payment, clock.now());
        System.out.println(closed.invoice());
        System.out.println("Barrier opens. Goodbye!");

        sensorSimulator.carLeaves(closed.spotId());        // simulation: the spot is FREE again
    }

    // F6.2 Pay (card, cash at the pay station, wallet)
    private PaymentMethod readPayment(String plate) {
        return switch (readLine("Pay by (1 = card, 2 = cash, 3 = SmartPark wallet): ")) {
            case "1" -> new PaymentMethod.Card(readLine("Last 4 digits of the card: "));
            case "2" -> new PaymentMethod.Cash(readDouble("Cash given (TND): "));
            case "3" -> new PaymentMethod.Wallet(userService.findUserByPlate(plate)     // the plate owner's account
                    .map(User::email)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "The wallet is for registered drivers: please pay by card or cash")));
            default -> throw new IllegalArgumentException("Payment must be 1, 2 or 3");
        };
    }

    // F1.1 Create a driver account
    private void register() {
        System.out.println("-- New driver account --");
        String firstName = readLine("First name: ");
        String lastName = readLine("Last name: ");
        String email = readLine("Email: ");
        String phone = readLine("Phone (Enter to skip): ");
        String password = readLine("Password: ");
        String plate = readLine("Plate of your car (e.g. 123 TU 4567): ");

        User driver = new User(null, firstName, lastName, email, phone, password, Role.DRIVER, Set.of(plate));
        userService.saveUser(driver);
        System.out.println("Account created. You can now log in.");
    }

    // The scheduler runs at each simulated minute: reminders, expired reservations (F4.4, F8.1)
    private void advanceTime() {
        schedulerService.advanceTime(readInt("Minutes to advance (1-1440): "));
        System.out.println("Time is now " + clock.now().toLocalTime() + ".");
    }

    // F1.2 Log in
    private void logIn() {
        String email = readLine("Email: ");
        String password = readLine("Password: ");
        userService.login(email, password).ifPresentOrElse(
                this::openMenuFor,
                () -> System.out.println("Wrong email or password."));
    }

    /** Each role has its own menu. Leaving that menu (choice 0) = logging out. */
    private void openMenuFor(User user) {
        System.out.println("Welcome " + user.fullName() + " (" + user.role() + ")");
        switch (user.role()) {
            case DRIVER -> driverController.run(user);
            case AGENT -> agentController.run(user);
            case ADMIN -> adminController.run(user);
        }
        System.out.println("Logged out.");
    }
}
