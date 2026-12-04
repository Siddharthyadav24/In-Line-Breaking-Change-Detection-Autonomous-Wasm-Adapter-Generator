package com.apibridge.api.dto;

import java.util.List;

public record CompatibilityErrorResponse(String code, String message, String legacyEndpoint, String currentEndpoint, List<String> details) {}
