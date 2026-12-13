package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;

import java.util.Scanner;

/**
 * Menu of a parking agent.
 * AdminController extends this class: an admin has every right of an agent (spec section 5).
 */
public class AgentController extends MenuController {

    protected final ParkingService parkingService;
    protected final ReservationService reservationService;
    protected User staff;     // the logged-in agent or admin

    public AgentController(Scanner scanner, ParkingService parkingService, ReservationService reservationService) {
        super(scanner);
        this.parkingService = parkingService;
        this.reservationService = reservationService;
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
                5. Cancel a reservation""");
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "1" -> ConsoleView.printLiveMap(parkingService.findAllSpots());
            case "2" -> putOutOfService();
            case "3" -> putBackInService();
            case "4" -> ConsoleView.printReservations(reservationService.findAllReservations());
            case "5" -> cancelReservation();
            default -> {
                return false;
            }
        }
        return true;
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

    // F2.4 The spot is repaired
    private void putBackInService() {
        ParkingSpot spot = parkingService.putBackInService(readLine("Spot id (e.g. L1-A-03): "));
        System.out.println("Spot " + spot.getId() + " is now " + spot.getStatus() + ".");
    }
}
