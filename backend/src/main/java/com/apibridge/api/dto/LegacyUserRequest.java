package com.apibridge.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record LegacyUserRequest(@NotBlank String fullName, @NotNull Integer age, @NotBlank @Pattern(regexp = "active|inactive|trial") String status) {}
