package com.apibridge.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserRequest(@NotBlank String displayName, @NotBlank String age, @NotBlank @Pattern(regexp = "active|inactive") String status, @NotBlank @Email String email) {}
