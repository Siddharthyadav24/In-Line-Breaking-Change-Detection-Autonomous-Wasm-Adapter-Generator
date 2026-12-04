package com.apibridge.api.persistence;

import com.apibridge.api.model.BreakingChange;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "breaking_changes")
public class BreakingChangeEntity {
    @Id
    private String id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id", nullable = false)
    private AnalysisEntity analysis;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private com.apibridge.api.model.Severity severity;
    @Column(name = "change_type", nullable = false)
    private String changeType;
    private String endpoint;
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;
    @Column(columnDefinition = "TEXT")
    private String explanation;
    @Column(name = "suggested_solution", columnDefinition = "TEXT")
    private String suggestedSolution;
    @Column(name = "confidence_score", nullable = false)
    private double confidenceScore;
    @Enumerated(EnumType.STRING)
    @Column(name = "resolution_status", nullable = false)
    private com.apibridge.api.model.ChangeStatus resolutionStatus;

    protected BreakingChangeEntity() {}

    public BreakingChangeEntity(String id, AnalysisEntity analysis, BreakingChange change) {
        this.id = id;
        this.analysis = analysis;
        this.severity = change.severity();
        this.changeType = change.changeType();
        this.endpoint = change.endpoint();
        this.oldValue = change.oldValue();
        this.newValue = change.newValue();
        this.explanation = change.explanation();
        this.suggestedSolution = change.suggestedSolution();
        this.confidenceScore = change.confidence();
        this.resolutionStatus = change.status();
    }

    public String getId() { return id; }
    public BreakingChange toDomain() {
        return new BreakingChange(id, severity, changeType, endpoint, oldValue, newValue, explanation,
                suggestedSolution, confidenceScore, resolutionStatus);
    }
}
