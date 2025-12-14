package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.entities.User;
import org.lab.enums.SystemRole;
import org.lab.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User register(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (user.getSystemRole() == null) {
            user.setSystemRole(SystemRole.DEVELOPER);
        }

        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User findById(Long id) {
        return userRepository.findById(id);
    }

    public boolean validateCredentials(String username, String password) {
        return userRepository.findByUsername(username)
                .map(user -> password.equals(user.getPassword()))
                .orElse(false);
    }

    public List<User> getUsersByRole(SystemRole role) {
        return userRepository.findAll().values().stream()
                .filter(user -> user.getSystemRole() == role)
                .collect(Collectors.toList());
    }

    public List<User> getUsersByIds(List<Long> userIds) {
        return userRepository.findAll().values().stream()
                .filter(user -> userIds.contains(user.getId()))
                .collect(Collectors.toList());
    }
}
