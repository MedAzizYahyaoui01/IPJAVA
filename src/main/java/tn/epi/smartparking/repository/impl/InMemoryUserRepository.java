package tn.epi.smartparking.repository.impl;

import tn.epi.smartparking.model.User;
import tn.epi.smartparking.repository.UserRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * {@link UserRepository} that keeps the users in a map, in memory.
 * Like a database IDENTITY column, it gives each new user the next id.
 */
public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> usersById = new LinkedHashMap<>();   // keeps the creation order
    private long nextId = 1;

    @Override
    public List<User> findAll() {
        return List.copyOf(usersById.values());
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(usersById.get(id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return usersById.values().stream()
                .filter(user -> user.email().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public Optional<User> findByPlate(String plate) {
        return usersById.values().stream()
                .filter(user -> user.owns(plate))
                .findFirst();
    }

    @Override
    public User save(User user) {
        User saved = user.id() == null ? user.withId(nextId++) : user;
        usersById.put(saved.id(), saved);
        return saved;
    }
}
