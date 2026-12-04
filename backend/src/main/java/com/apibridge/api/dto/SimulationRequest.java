package com.apibridge.api.dto;
import jakarta.validation.constraints.NotBlank;
public record SimulationRequest(@NotBlank String json) {}