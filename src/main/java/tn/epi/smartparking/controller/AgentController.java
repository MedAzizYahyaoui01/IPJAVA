package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.AccessService;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;

import java.util.OptionalDouble;
import java.util.Scanner;

/**
 * Menu of a parking agent.
 * AdminController extends this class: an admin has every right of an agent (spec section 5).
 */
public class AgentController extends MenuController {

    protected final ParkingService parkingService;
    protected final ReservationService reservationService;
    protected final AccessService accessService;
    protected final AnalyticsService analyticsService;
    protected final NotificationService notificationService;
    protected User staff;     // the logged-in agent or admin

    public AgentController(Scanner scanner, ParkingService parkingService, ReservationService reservationService,
                           AccessService accessService, AnalyticsService analyticsService,
                           NotificationService notificationService) {
        super(scanner);
        this.parkingService = parkingService;
        this.reservationService = reservationService;
        this.accessService = accessService;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
    }

    /** Shows the menu until the agent logs out. */
    public void run(User loggedInStaff) {
        this.staff = loggedInStaff;
        loop();
    }

    @Override
    protected void printMenu() {
        System.out.println("\n==== " + staff.role() + ": " + staff.fullName() + " ====");
        printOptions();
        System.out.println("0. Log out");
    }

    /** The agent options. The admin menu adds its own options after these. */
    protected void printOptions() {
        System.out.println("""
                1. Live map
                2. Put a spot out of service
                3. Put a spot back in service
                4. Reservations
                5. Cancel a reservation
                6. Open the barrier manually
                7. Statistics and forecast
                8. Alerts""");
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "1" -> ConsoleView.printLiveMap(parkingService.findAllSpots());
            case "2" -> putOutOfService();
            case "3" -> putBackInService();
            case "4" -> ConsoleView.printReservations(reservationService.findAllReservations());
            case "5" -> cancelReservation();
            case "6" -> openBarrierManually();
            case "7" -> showStatistics();
            case "8" -> ConsoleView.printNotifications("Alerts for the agents", notificationService.findAgentAlerts());
            default -> {
                return false;
            }
        }
        return true;
    }

    // F7.1 Occupancy now and per zone, F7.3 forecast per hour, F7.4 suggested price
    private void showStatistics() {
        System.out.printf("Occupancy now: %.0f %% of the usable spots (vehicles inside: %d)%n",
                analyticsService.occupancyRate() * 100, accessService.vehiclesInside());
        analyticsService.occupancyByZone()
                .forEach((zone, rate) -> System.out.printf("  %s  %3.0f %%%n", zone, rate * 100));

        System.out.println("Forecast per hour (average of the past days) and suggested peak price:");
        for (int hour = 0; hour < 24; hour++) {
            OptionalDouble forecast = analyticsService.forecast(hour);
            if (forecast.isEmpty()) {
                System.out.printf("  %02dh   no data%n", hour);
                continue;
            }
            double rate = forecast.getAsDouble();
            String bar = "#".repeat((int) Math.round(rate * 20));      // 20 '#' = 100 %
            System.out.printf("  %02dh  %3.0f %%  %-20s  x%s%n",
                    hour, rate * 100, bar, analyticsService.suggestedMultiplier(hour));
        }
    }

    // F2.4 Spot out of service (broken sensor, works, ...)
    private void putOutOfService() {
        ParkingSpot spot = parkingService.putOutOfService(readLine("Spot id (e.g. L1-A-03): "));
        System.out.println("Spot " + spot.getId() + " is now " + spot.getStatus() + ".");
    }

    // F4.3 An agent can cancel any reservation; the driver is told
    private void cancelReservation() {
        ConsoleView.printReservations(reservationService.findAllReservations());
        reservationService.cancel((long) readInt("Reservation number: "), staff);
        System.out.println("Reservation cancelled.");
    }

    // F5.4 Agent override, e.g. the camera cannot read a dirty plate
    private void openBarrierManually() {
        accessService.openBarrierManually(staff, readLine("Reason: "));
        System.out.println("Barrier opened.");
    }

    // F2.4 The spot is repaired
    private void putBackInService() {
        ParkingSpot spot = parkingService.putBackInService(readLine("Spot id (e.g. L1-A-03): "));
        System.out.println("Spot " + spot.getId() + " is now " + spot.getStatus() + ".");
    }
}
