package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.UserService;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Scanner;
import java.util.TreeSet;

/**
 * Menu of a logged-in driver.
 */
public class DriverController extends MenuController {

    private final UserService userService;
    private final ParkingService parkingService;
    private final ReservationService reservationService;
    private final AnalyticsService analyticsService;
    private final NotificationService notificationService;
    private final SimulatedClock clock;
    private User driver;     // the logged-in driver (replaced when the account changes)

    public DriverController(Scanner scanner, UserService userService, ParkingService parkingService,
                            ReservationService reservationService, AnalyticsService analyticsService,
                            NotificationService notificationService, SimulatedClock clock) {
        super(scanner);
        this.userService = userService;
        this.parkingService = parkingService;
        this.reservationService = reservationService;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
        this.clock = clock;
    }

    /** Shows the driver menu until the driver logs out. */
    public void run(User loggedInDriver) {
        this.driver = loggedInDriver;
        loop();
    }

    @Override
    protected void printMenu() {
        System.out.println("""

                ==== Driver: %s (time %s) ====
                1. Search free spots
                2. Reserve a spot
                3. My reservations
                4. Cancel a reservation
                5. My account
                6. Add a plate
                7. My messages
                0. Log out""".formatted(driver.fullName(), clock.now().toLocalTime()));
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "1" -> searchFreeSpots();
            case "2" -> reserve();
            case "3" -> ConsoleView.printReservations(reservationService.findReservationsOf(driver.email()));
            case "4" -> cancelReservation();
            case "5" -> ConsoleView.printUser(driver);
            case "6" -> addPlate();
            case "7" -> ConsoleView.printNotifications("Your messages", notificationService.findMessagesOf(driver.email()));
            default -> {
                return false;
            }
        }
        return true;
    }

    // F4.1 Search free spots, with the forecast for the hour the driver wants to come (F7.3)
    private void searchFreeSpots() {
        String typeChoice = readLine("Type (Enter = any, 1 = standard, 2 = disabled, 3 = electric, 4 = motorbike): ");
        SpotType type = typeChoice.isEmpty() ? null : toSpotType(typeChoice);
        LocalTime time = readTime("At what time do you want to come? (HH:MM): ");

        List<ParkingSpot> free = parkingService.findFreeSpots(type);
        if (free.isEmpty()) {
            System.out.println("No free spot of this type now. Try another type, or later.");
        } else {
            System.out.println("Free now (" + free.size() + "): " + idsOf(free));
        }

        OptionalDouble forecast = analyticsService.forecast(time.getHour());
        if (forecast.isPresent()) {
            System.out.printf("Forecast at %dh: about %.0f %% of the car park is used on past days.%n",
                    time.getHour(), forecast.getAsDouble() * 100);
        } else {
            System.out.println("Forecast at " + time.getHour() + "h: no history yet.");
        }
    }

    // F4.2 Reserve a spot (held 15 minutes after the start time)
    private void reserve() {
        ParkingSpot spot = parkingService.findSpot(readLine("Spot id (e.g. L1-A-03): "));
        if (!spot.isFree()) {
            // Workflow 6.2: "Spot free? no -> suggest another one"
            List<ParkingSpot> others = parkingService.findFreeSpots(spot.getType());
            System.out.println("Spot " + spot.getId() + " is " + spot.getStatus() + ". Free " + spot.getType()
                    + " spots now: " + (others.isEmpty() ? "none, try later" : idsOf(others)));
            return;
        }
        String plate = choosePlate();
        LocalTime time = readTime("Start time today (HH:MM): ");
        LocalDateTime start = clock.now().toLocalDate().atTime(time);

        Reservation reservation = reservationService.reserve(driver, plate, spot.getId(), start, clock.now());
        System.out.println("Done: reservation #" + reservation.id() + ".");
    }

    private static String idsOf(List<ParkingSpot> spots) {
        return String.join(", ", spots.stream().map(ParkingSpot::getId).toList());
    }

    // F4.3 Cancel a reservation
    private void cancelReservation() {
        ConsoleView.printReservations(reservationService.findReservationsOf(driver.email()));
        reservationService.cancel((long) readInt("Reservation number: "), driver);
        System.out.println("Reservation cancelled.");
    }

    // F1.3 Manage registered vehicles
    private void addPlate() {
        String plate = readLine("New plate: ");
        driver = userService.addPlate(driver.id(), plate);   // a record never changes: we get a new User
        System.out.println("Plate added.");
        ConsoleView.printUser(driver);
    }

    /** The driver's only plate, or the one they type when they have several. */
    private String choosePlate() {
        if (driver.plates().size() == 1) {
            return driver.plates().iterator().next();
        }
        return readLine("Plate (" + String.join(", ", new TreeSet<>(driver.plates())) + "): ");
    }
}
