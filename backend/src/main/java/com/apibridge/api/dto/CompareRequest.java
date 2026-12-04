package com.apibridge.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CompareRequest(@NotBlank String oldSpec, @NotBlank String newSpec) {}