package org.lab.repository;

import org.lab.entities.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepository extends InMemoryRepository<User> {

    public Optional<User> findByUsername(String username) {
        return storage.values().stream()
                .filter(user -> username.equals(user.getUsername()))
                .findFirst();
    }

    public Optional<User> findByEmail(String email) {
        return storage.values().stream()
                .filter(user -> email.equals(user.getEmail()))
                .findFirst();
    }
}
