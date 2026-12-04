package com.apibridge.api.dto;

import com.apibridge.api.persistence.UserEntity;
import java.time.Instant;

public record UserResponse(String id, String displayName, String age, String status, String email, Instant createdAt) {
    public static UserResponse from(UserEntity user) { return new UserResponse(user.getId(), user.getDisplayName(), user.getAge(), user.getStatus(), user.getEmail(), user.getCreatedAt()); }
}
