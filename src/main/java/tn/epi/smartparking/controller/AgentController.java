package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.ParkingService;

import java.util.Scanner;

/**
 * Menu of a parking agent.
 * AdminController extends this class: an admin has every right of an agent (spec section 5).
 */
public class AgentController extends MenuController {

    protected final ParkingService parkingService;
    protected User staff;     // the logged-in agent or admin

    public AgentController(Scanner scanner, ParkingService parkingService) {
        super(scanner);
        this.parkingService = parkingService;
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
                3. Put a spot back in service""");
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "1" -> ConsoleView.printLiveMap(parkingService.findAllSpots());
            case "2" -> putOutOfService();
            case "3" -> putBackInService();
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

    // F2.4 The spot is repaired
    private void putBackInService() {
        ParkingSpot spot = parkingService.putBackInService(readLine("Spot id (e.g. L1-A-03): "));
        System.out.println("Spot " + spot.getId() + " is now " + spot.getStatus() + ".");
    }
}
