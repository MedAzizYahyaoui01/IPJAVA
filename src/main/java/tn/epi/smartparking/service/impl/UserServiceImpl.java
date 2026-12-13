package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.service.UserService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Default implementation of {@link UserService}. Accounts are kept in memory for now.
 */
public class UserServiceImpl implements UserService {

    private final Map<String, User> usersByEmail = new HashMap<>();

    @Override
    public User register(String email, String password, String fullName, Set<String> plates) {
        if (usersByEmail.containsKey(email)) {
            throw new IllegalStateException("Email already used: " + email);
        }
        User user = new User(email, password, fullName, Role.DRIVER, plates);
        usersByEmail.put(email, user);
        return user;
    }

    @Override
    public User createStaff(String email, String password, String fullName, Role role) {
        User user = new User(email, password, fullName, role, Set.of());
        usersByEmail.put(email, user);
        return user;
    }

    @Override
    public Optional<User> login(String email, String password) {
        return Optional.ofNullable(usersByEmail.get(email))
                .filter(u -> u.password().equals(password));
    }

    @Override
    public Optional<User> findByPlate(String plate) {
        return usersByEmail.values().stream().filter(u -> u.owns(plate)).findFirst();
    }
}
