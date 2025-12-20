package org.lab.domain.port;

import java.util.Optional;
import org.lab.domain.model.user.User;

public interface UserRepositoryPort {
    User save(User user);

    Optional<User> findById(String id);
}
