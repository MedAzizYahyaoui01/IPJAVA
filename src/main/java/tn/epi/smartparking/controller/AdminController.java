package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.model.Tariff;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.BillingService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.UserService;

import java.util.Scanner;
import java.util.Set;

/**
 * Menu of an administrator: every agent option (inherited) plus the admin options, numbered from 11.
 */
public class AdminController extends AgentController {

    private final UserService userService;
    private final BillingService billingService;

    public AdminController(Scanner scanner, ParkingService parkingService, UserService userService,
                           BillingService billingService) {
        super(scanner, parkingService);
        this.userService = userService;
        this.billingService = billingService;
    }

    @Override
    protected void printOptions() {
        super.printOptions();
        System.out.println("""
                --- Admin ---
                11. List accounts
                12. Create a staff account
                13. Add a spot
                14. Remove a spot
                15. View and change the tariff""");
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "11" -> ConsoleView.printUsers(userService.findAllUsers());
            case "12" -> createStaffAccount();
            case "13" -> addSpot();
            case "14" -> removeSpot();
            case "15" -> changeTariff();
            default -> {
                return super.handle(choice);   // an agent option
            }
        }
        return true;
    }

    // F1.4 Manage staff accounts and roles
    private void createStaffAccount() {
        System.out.println("-- New staff account --");
        String firstName = readLine("First name: ");
        String lastName = readLine("Last name: ");
        String email = readLine("Email: ");
        String phone = readLine("Phone (Enter to skip): ");
        String password = readLine("Password: ");
        Role role = switch (readLine("Role (1 = agent, 2 = admin): ")) {
            case "1" -> Role.AGENT;
            case "2" -> Role.ADMIN;
            default -> throw new IllegalArgumentException("Role must be 1 or 2");
        };

        User saved = userService.saveUser(
                new User(null, firstName, lastName, email, phone, password, role, Set.of()));
        System.out.println("Account #" + saved.id() + " created for " + saved.fullName() + " (" + role + ").");
    }

    // F2.2 Add a spot
    private void addSpot() {
        int level = readInt("Level (0-9): ");
        String zone = readLine("Zone (one letter): ");
        int number = readInt("Number (1-99): ");
        SpotType type = switch (readLine("Type (1 = standard, 2 = disabled, 3 = electric, 4 = motorbike): ")) {
            case "1" -> SpotType.STANDARD;
            case "2" -> SpotType.DISABLED;
            case "3" -> SpotType.ELECTRIC;
            case "4" -> SpotType.MOTORBIKE;
            default -> throw new IllegalArgumentException("Type must be 1, 2, 3 or 4");
        };
        ParkingSpot spot = parkingService.addSpot(level, zone, number, type);
        System.out.println("Spot " + spot.getId() + " added.");
    }

    // F2.2 Remove a spot
    private void removeSpot() {
        String spotId = readLine("Spot id (e.g. L1-A-03): ");
        parkingService.removeSpot(spotId);
        System.out.println("Spot removed.");
    }

    // F2.3 Define tariffs
    private void changeTariff() {
        ConsoleView.printTariff(billingService.getTariff());
        if (!readLine("Change it? (y/n): ").equalsIgnoreCase("y")) {
            return;
        }
        double hourlyRate = readDouble("New price per hour (TND): ");
        double dailyCap = readDouble("New maximum per day (TND): ");
        Tariff newTariff = billingService.getTariff().withPrices(hourlyRate, dailyCap);   // checks the values
        billingService.updateTariff(newTariff);
        System.out.println("Tariff changed.");
        ConsoleView.printTariff(newTariff);
    }
}
