package com.apibridge.api.model;

public record BreakingChange(String id, Severity severity, String changeType, String endpoint,
                             String oldValue, String newValue, String explanation,
                             String suggestedSolution, double confidence, ChangeStatus status) {}