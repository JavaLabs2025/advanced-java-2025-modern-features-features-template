package org.lab.infrastructure.adapter;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.lab.domain.model.user.User;
import org.lab.domain.port.UserRepositoryPort;

public class InMemoryUserRepositoryAdapter implements UserRepositoryPort {
    private final Map<String, User> storage = new ConcurrentHashMap<>();

    @Override
    public User save(User user) {
        storage.put(user.id(), user);
        return user;
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }
}
