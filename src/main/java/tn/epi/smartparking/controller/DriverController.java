package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.UserService;

import java.util.Scanner;

/**
 * Menu of a logged-in driver.
 */
public class DriverController extends MenuController {

    private final UserService userService;
    private User driver;     // the logged-in driver (replaced when the account changes)

    public DriverController(Scanner scanner, UserService userService) {
        super(scanner);
        this.userService = userService;
    }

    /** Shows the driver menu until the driver logs out. */
    public void run(User loggedInDriver) {
        this.driver = loggedInDriver;
        loop();
    }

    @Override
    protected void printMenu() {
        System.out.println("""

                ==== Driver: %s ====
                1. My account
                2. Add a plate
                0. Log out""".formatted(driver.fullName()));
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "1" -> ConsoleView.printUser(driver);
            case "2" -> addPlate();
            default -> {
                return false;
            }
        }
        return true;
    }

    // F1.3 Manage registered vehicles
    private void addPlate() {
        String plate = readLine("New plate: ");
        driver = userService.addPlate(driver.id(), plate);   // a record never changes: we get a new User
        System.out.println("Plate added.");
        ConsoleView.printUser(driver);
    }
}
