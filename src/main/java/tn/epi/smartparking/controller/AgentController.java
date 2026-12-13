package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.User;

import java.util.Scanner;

/**
 * Menu of a parking agent.
 * AdminController extends this class: an admin has every right of an agent (spec section 5).
 */
public class AgentController extends MenuController {

    protected final ParkingLot lot;
    protected User staff;     // the logged-in agent or admin

    public AgentController(Scanner scanner, ParkingLot lot) {
        super(scanner);
        this.lot = lot;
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
        System.out.println("1. Live map");
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "1" -> ConsoleView.printLiveMap(lot);
            default -> {
                return false;
            }
        }
        return true;
    }
}
