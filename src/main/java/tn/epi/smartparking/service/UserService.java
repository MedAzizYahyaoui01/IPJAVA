package tn.epi.smartparking.service;

import tn.epi.smartparking.model.User;

import java.util.List;
import java.util.Optional;

/**
 * M1 - Service for user accounts and login.
 */
public interface UserService {

    /** Returns all accounts, in creation order (F1.4). */
    List<User> findAllUsers();

    /** Returns the owner of a plate, or empty. Used at the entry barrier (F5.1). */
    Optional<User> findUserByPlate(String plate);

    /**
     * Saves a new account: a driver who registers (F1.1) or a staff member created by an admin (F1.4).
     *
     * @throws IllegalArgumentException if the email or one of the plates is already used.
     */
    User saveUser(User user);

    /** Returns the user if the email and password match, or empty (F1.2). */
    Optional<User> login(String email, String password);

    /**
     * Adds a plate to a driver's account (F1.3).
     *
     * @throws IllegalArgumentException if the user does not exist or the plate is already registered.
     */
    User addPlate(Long userId, String plate);
}
