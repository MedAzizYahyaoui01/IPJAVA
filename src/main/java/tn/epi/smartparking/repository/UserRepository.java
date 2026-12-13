package tn.epi.smartparking.repository;

import tn.epi.smartparking.model.User;

import java.util.List;
import java.util.Optional;

/**
 * M1 - Storage of user accounts.
 * Same method names as the repositories of the course, so a database version could
 * replace the in-memory one without changing the services.
 */
public interface UserRepository {

    /** Returns all users, in the order they were created. */
    List<User> findAll();

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    /** Returns the user who owns this plate, or empty. */
    Optional<User> findByPlate(String plate);

    /** Saves a new user (it gets an id) or replaces the user with the same id. */
    User save(User user);
}
