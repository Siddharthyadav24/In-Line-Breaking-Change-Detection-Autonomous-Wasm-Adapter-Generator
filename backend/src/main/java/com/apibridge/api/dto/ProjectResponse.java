package com.apibridge.api.dto;

import com.apibridge.api.persistence.ApiProjectEntity;
import java.time.Instant;

public record ProjectResponse(String id, String name, String description, Instant createdAt, Instant updatedAt) {
    public static ProjectResponse from(ApiProjectEntity project) {
        return new ProjectResponse(project.getId(), project.getName(), project.getDescription(), project.getCreatedAt(), project.getUpdatedAt());
    }
}
