package tn.epi.smartparking.controller;

import java.util.Scanner;

/**
 * Parent class of every console menu: shows the options, reads a choice, runs it,
 * and prints the message when a service refuses the action. Choice 0 always goes back.
 */
public abstract class MenuController {

    private final Scanner scanner;

    protected MenuController(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Prints the options of this menu. */
    protected abstract void printMenu();

    /** Runs one choice. Returns false if the choice is not in this menu. */
    protected abstract boolean handle(String choice);

    /** Shows the menu again and again until the user chooses 0. */
    protected void loop() {
        while (true) {
            printMenu();
            String choice = readLine("> ");
            if (choice.equals("0")) {
                return;
            }
            try {
                if (!handle(choice)) {
                    System.out.println("Unknown choice.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                // A business rule was broken: show the service's message, as in the course example
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    /** Prints a question and returns the answer, without spaces around it. */
    protected String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {          // no more input (Ctrl+D, or end of a piped file)
            System.out.println();
            System.out.println("Bye.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    /** Reads a whole number. */
    protected int readInt(String prompt) {
        String text = readLine(prompt);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a whole number");
        }
    }

    /** Reads a decimal number; "2.5" and "2,5" are both accepted. */
    protected double readDouble(String prompt) {
        String text = readLine(prompt);
        try {
            return Double.parseDouble(text.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a number");
        }
    }
}
