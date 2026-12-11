package com.user.management.UserRegistration.dto;

import java.time.LocalDateTime;

public record UserResponse(String id, String name, String email,
                           String phoneNumber, LocalDateTime createdAt) {
}
