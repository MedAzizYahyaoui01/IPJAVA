package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.SchedulerService;
import tn.epi.smartparking.service.UserService;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.util.Scanner;
import java.util.Set;

/**
 * Main menu, before login: what anyone at the car park can do.
 */
public class MainController extends MenuController {

    private final ParkingService parkingService;
    private final UserService userService;
    private final SchedulerService schedulerService;
    private final SimulatedClock clock;
    private final DriverController driverController;
    private final AgentController agentController;
    private final AdminController adminController;
    private final SimulatorController simulatorController;

    public MainController(Scanner scanner, ParkingService parkingService, UserService userService,
                          SchedulerService schedulerService, SimulatedClock clock, DriverController driverController, AgentController agentController,
                          AdminController adminController, SimulatorController simulatorController) {
        super(scanner);
        this.parkingService = parkingService;
        this.userService = userService;
        this.schedulerService = schedulerService;
        this.clock = clock;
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
                2. Register as a driver
                3. Log in
                4. Sensor simulator
                5. Advance time
                0. Quit""".formatted(clock.now().toLocalDate(), clock.now().toLocalTime()));
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "1" -> ConsoleView.printLiveMap(parkingService.findAllSpots());
            case "2" -> register();
            case "3" -> logIn();
            case "4" -> simulatorController.run();
            case "5" -> advanceTime();
            default -> {
                return false;
            }
        }
        return true;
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
