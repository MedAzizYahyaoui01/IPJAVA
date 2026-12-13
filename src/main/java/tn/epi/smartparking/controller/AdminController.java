package tn.epi.smartparking.controller;

import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.UserService;

import java.util.Scanner;
import java.util.Set;

/**
 * Menu of an administrator: every agent option (inherited) plus the admin options, numbered from 11.
 */
public class AdminController extends AgentController {

    private final UserService userService;

    public AdminController(Scanner scanner, ParkingLot lot, UserService userService) {
        super(scanner, lot);
        this.userService = userService;
    }

    @Override
    protected void printOptions() {
        super.printOptions();
        System.out.println("""
                --- Admin ---
                11. List accounts
                12. Create a staff account""");
    }

    @Override
    protected boolean handle(String choice) {
        switch (choice) {
            case "11" -> ConsoleView.printUsers(userService.findAllUsers());
            case "12" -> createStaffAccount();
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
}
