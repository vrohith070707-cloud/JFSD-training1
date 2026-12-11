package com.user.management.UserRegistration.service;

import com.user.management.UserRegistration.common.exception.DuplicateEmailException;
import com.user.management.UserRegistration.common.exception.ResourceNotFoundException;
import com.user.management.UserRegistration.config.PasswordConfig;
import com.user.management.UserRegistration.dto.RegisterRequest;
import com.user.management.UserRegistration.dto.UpdateUserRequest;
import com.user.management.UserRegistration.dto.UserResponse;
import com.user.management.UserRegistration.model.User;
import com.user.management.UserRegistration.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordConfig passwordConfig;

    public UserService(UserRepository userRepository, PasswordConfig passwordConfig) {
        this.userRepository = userRepository;
        this.passwordConfig = passwordConfig;
    }

    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        User user = new User(null, request.getName().trim(), email,
                passwordConfig.encode(request.getPassword()), request.getPhoneNumber().trim(),
                LocalDateTime.now());
        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse getUserById(String id) {
        return toResponse(findUser(id));
    }

    public UserResponse updateUser(String id, UpdateUserRequest request) {
        User user = findUser(id);
        String email = normalizeEmail(request.getEmail());
        userRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new DuplicateEmailException("An account with this email already exists");
            }
        });

        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPhoneNumber(request.getPhoneNumber().trim());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPasswordHash(passwordConfig.encode(request.getPassword()));
        }
        return toResponse(userRepository.save(user));
    }

    public void deleteUser(String id) {
        User user = findUser(id);
        userRepository.delete(user);
    }

    private User findUser(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getPhoneNumber(), user.getCreatedAt());
    }
}
