package com.apibridge.api.persistence;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "transformation_events")
public class TransformationEventEntity {
    @Id private String id;
    @Column(name = "analysis_id") private String analysisId;
    @Column(name = "legacy_endpoint", nullable = false) private String legacyEndpoint;
    @Column(name = "current_endpoint", nullable = false) private String currentEndpoint;
    @Column(name = "original_request_json", nullable = false, columnDefinition = "TEXT") private String originalRequestJson;
    @Column(name = "transformed_request_json", columnDefinition = "TEXT") private String transformedRequestJson;
    @Column(name = "response_json", columnDefinition = "TEXT") private String responseJson;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TransformationOutcome outcome;
    @Column(name = "failure_reason", columnDefinition = "TEXT") private String failureReason;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected TransformationEventEntity() {}
    public TransformationEventEntity(String id, String analysisId, String legacyEndpoint, String currentEndpoint, String originalRequestJson, String transformedRequestJson, String responseJson, TransformationOutcome outcome, String failureReason, Instant createdAt) {
        this.id = id; this.analysisId = analysisId; this.legacyEndpoint = legacyEndpoint; this.currentEndpoint = currentEndpoint; this.originalRequestJson = originalRequestJson; this.transformedRequestJson = transformedRequestJson; this.responseJson = responseJson; this.outcome = outcome; this.failureReason = failureReason; this.createdAt = createdAt;
    }
    public String getId() { return id; }
    public String getLegacyEndpoint() { return legacyEndpoint; }
    public String getCurrentEndpoint() { return currentEndpoint; }
    public String getOriginalRequestJson() { return originalRequestJson; }
    public String getTransformedRequestJson() { return transformedRequestJson; }
    public String getResponseJson() { return responseJson; }
    public TransformationOutcome getOutcome() { return outcome; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
}
