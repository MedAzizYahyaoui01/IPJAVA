package tn.epi.smartparking.service;

import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.User;

import java.util.Optional;
import java.util.Set;

/**
 * M1 - Service for accounts and login.
 */
public interface UserService {

    /**
     * Creates a driver account (F1.1).
     *
     * @throws IllegalStateException if the email is already used.
     */
    User register(String email, String password, String fullName, Set<String> plates);

    /** Creates an agent or admin account (F1.4). */
    User createStaff(String email, String password, String fullName, Role role);

    /** Returns the user if the email and password match, or empty (F1.2). */
    Optional<User> login(String email, String password);

    /** Returns the owner of a plate, or empty. Used at the entry barrier (F5.1). */
    Optional<User> findByPlate(String plate);
}
