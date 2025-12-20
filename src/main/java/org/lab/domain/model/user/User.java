package org.lab.domain.model.user;

import java.util.Objects;

public record User(String id, String name) {

    public User {
        Objects.requireNonNull(id, "User ID cannot be null");
        Objects.requireNonNull(name, "User Name cannot be null");
    }
}
