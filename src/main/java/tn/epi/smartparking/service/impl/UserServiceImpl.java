package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.User;
import tn.epi.smartparking.repository.UserRepository;
import tn.epi.smartparking.service.UserService;

import java.util.List;
import java.util.Optional;

/**
 * Default implementation of {@link UserService}.
 */
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> findUserByPlate(String plate) {
        return userRepository.findByPlate(plate);
    }

    @Override
    public User saveUser(User user) {
        userRepository.findByEmail(user.email()).ifPresent(existing -> {
            throw new IllegalArgumentException(
                    "A user with email '" + user.email() + "' already exists.");
        });
        for (String plate : user.plates()) {
            checkPlateIsFree(plate);
        }
        return userRepository.save(user);
    }

    @Override
    public Optional<User> login(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(user -> user.password().equals(password));
    }

    @Override
    public User addPlate(Long userId, String plate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        checkPlateIsFree(plate);
        return userRepository.save(user.withPlate(plate));
    }

    /** A plate can belong to one account only, so the barrier knows whose car it is. */
    private void checkPlateIsFree(String plate) {
        userRepository.findByPlate(plate).ifPresent(owner -> {
            throw new IllegalArgumentException("Plate '" + plate + "' is already registered.");
        });
    }
}
