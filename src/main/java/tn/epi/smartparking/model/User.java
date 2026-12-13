package tn.epi.smartparking.model;

import java.util.HashSet;
import java.util.Set;

/**
 * M1 - An account: a driver, an agent or an admin (the Visitor has no account).
 * A record: immutable data, with constructor, accessors, equals, hashCode and toString for free.
 * The checks in the compact constructor follow the rules of the User entity of the course example.
 *
 * @param id       given by the repository when the user is saved (null before)
 * @param phone    optional, may be empty
 * @param password kept in plain text (a real system would store a hash)
 * @param plates   licence plates of the driver's vehicles (empty for staff)
 */
public record User(Long id, String firstName, String lastName, String email, String phone,
                   String password, Role role, Set<String> plates) {

    public User {
        checkName(firstName, "First name");
        checkName(lastName, "Last name");
        if (email == null || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Please provide a valid email address");
        }
        if (phone == null || !phone.matches("^$|^[+]?[0-9\\s\\-().]{7,20}$")) {
            throw new IllegalArgumentException("Please provide a valid phone number");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }
        Set<String> normalized = new HashSet<>();
        for (String plate : plates) {
            normalized.add(normalizePlate(plate));
        }
        plates = Set.copyOf(normalized);   // immutable copy
    }

    /** Returns the same user with an id. Used by the repository when it saves a new user. */
    public User withId(Long newId) {
        return new User(newId, firstName, lastName, email, phone, password, role, plates);
    }

    /** Returns a new user with one more plate: a record is never modified (F1.3). */
    public User withPlate(String plate) {
        Set<String> newPlates = new HashSet<>(plates);
        newPlates.add(plate);
        return new User(id, firstName, lastName, email, phone, password, role, newPlates);
    }

    public String fullName() {
        return firstName + " " + lastName;
    }

    public boolean owns(String plate) {
        return plates.contains(normalizePlate(plate));
    }

    /** " 123 tu  4567" becomes "123 TU 4567", so a typed plate matches the stored one. */
    public static String normalizePlate(String plate) {
        if (plate == null || plate.isBlank()) {
            throw new IllegalArgumentException("Plate is required");
        }
        return plate.trim().toUpperCase().replaceAll("\\s+", " ");
    }

    private static void checkName(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
        if (value.length() < 2 || value.length() > 50) {
            throw new IllegalArgumentException(label + " must be between 2 and 50 characters");
        }
    }
}
