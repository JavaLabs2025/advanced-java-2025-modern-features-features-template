package org.lab.repository;

import org.lab.model.User;

import java.util.Optional;

public class UserRepository extends InMemoryRepository<User> {

    @Override
    protected String getEntityName() {
        return User.ENTITY_NAME;
    }

    public Optional<User> findByUsername(String username) {
        return storage.values().stream()
                .filter(user -> user.username().equals(username))
                .findFirst();
    }

    public Optional<User> findByEmail(String email) {
        return storage.values().stream()
                .filter(user -> user.email().equalsIgnoreCase(email))
                .findFirst();
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }
}
