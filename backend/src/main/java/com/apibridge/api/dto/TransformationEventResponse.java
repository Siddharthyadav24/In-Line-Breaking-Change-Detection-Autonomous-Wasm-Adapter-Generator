package com.apibridge.api.dto;

import com.apibridge.api.persistence.TransformationEventEntity;
import java.time.Instant;

public record TransformationEventResponse(String id, String legacyEndpoint, String currentEndpoint, String originalRequestJson, String transformedRequestJson, String responseJson, String outcome, String failureReason, Instant createdAt) {
    public static TransformationEventResponse from(TransformationEventEntity event) { return new TransformationEventResponse(event.getId(), event.getLegacyEndpoint(), event.getCurrentEndpoint(), event.getOriginalRequestJson(), event.getTransformedRequestJson(), event.getResponseJson(), event.getOutcome().name(), event.getFailureReason(), event.getCreatedAt()); }
}
