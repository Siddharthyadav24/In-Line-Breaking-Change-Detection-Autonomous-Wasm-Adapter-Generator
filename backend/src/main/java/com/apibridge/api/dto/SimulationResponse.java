package com.apibridge.api.dto;
import java.util.List;
public record SimulationResponse(boolean success, String transformedJson, List<String> errors) {}