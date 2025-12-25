package org.lab.service;

import org.lab.exception.ProjectManagementException.DuplicateEntityException;
import org.lab.exception.ProjectManagementException.EntityNotFoundException;
import org.lab.model.User;
import org.lab.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String email, String fullName) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateEntityException("User", "username", username);
        }
        
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEntityException("User", "email", email);
        }
        
        User user = User.of(username, email, fullName);
        return userRepository.save(user);
    }

    public User getById(UUID userId) {
        return userRepository.getById(userId);
    }

    public Optional<User> findById(UUID userId) {
        return userRepository.findById(userId);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new EntityNotFoundException("User", username));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public boolean exists(UUID userId) {
        return userRepository.existsById(userId);
    }

    public List<User> findByIds(List<UUID> userIds) {
        return userIds.stream()
            .map(userRepository::findById)
            .flatMap(Optional::stream)
            .toList();
    }
}
