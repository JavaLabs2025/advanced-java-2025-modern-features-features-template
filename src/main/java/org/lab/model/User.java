package org.lab.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import com.google.common.base.MoreObjects;

public record User(
        UUID id,
        String username,
        String email,
        String fullName,
        LocalDateTime registeredAt
) implements Entity {
    public static final String ENTITY_NAME = "User";

    @Override
    public String entityName() {
        return ENTITY_NAME;
    }

    public User {
        Objects.requireNonNull(username, "username must not be null");
        Objects.requireNonNull(email, "email must not be null");
        Objects.requireNonNull(fullName, "fullName must not be null");
    }

    public static User of(String username, String email, String fullName) {
        return new User(UUID.randomUUID(), username, email, fullName, LocalDateTime.now());
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("id", id)
                .add("username", username)
                .add("fullName", fullName)
                .add("email", email)
                .add("registeredAt", registeredAt)
                .toString();
    }
}
