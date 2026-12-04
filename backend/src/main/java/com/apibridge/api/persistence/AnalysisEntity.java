package com.apibridge.api.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "analyses")
public class AnalysisEntity {
    @Id
    private String id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private ApiProjectEntity project;
    @ManyToOne(optional = false)
    @JoinColumn(name = "old_contract_id", nullable = false)
    private ApiContractEntity oldContract;
    @ManyToOne(optional = false)
    @JoinColumn(name = "new_contract_id", nullable = false)
    private ApiContractEntity newContract;
    @Column(name = "total_findings", nullable = false)
    private int totalFindings;
    @Column(name = "auto_fixable_count", nullable = false)
    private int autoFixableCount;
    @Column(name = "manual_review_count", nullable = false)
    private int manualReviewCount;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @OneToMany(mappedBy = "analysis", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BreakingChangeEntity> breakingChanges = new ArrayList<>();
    @OneToMany(mappedBy = "analysis", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AdapterArtifactEntity> artifacts = new ArrayList<>();

    protected AnalysisEntity() {}

    public AnalysisEntity(String id, ApiProjectEntity project, ApiContractEntity oldContract, ApiContractEntity newContract,
                           int totalFindings, int autoFixableCount, int manualReviewCount, Instant createdAt) {
        this.id = id;
        this.project = project;
        this.oldContract = oldContract;
        this.newContract = newContract;
        this.totalFindings = totalFindings;
        this.autoFixableCount = autoFixableCount;
        this.manualReviewCount = manualReviewCount;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public ApiProjectEntity getProject() { return project; }
    public ApiContractEntity getOldContract() { return oldContract; }
    public ApiContractEntity getNewContract() { return newContract; }
    public int getTotalFindings() { return totalFindings; }
    public int getAutoFixableCount() { return autoFixableCount; }
    public int getManualReviewCount() { return manualReviewCount; }
    public Instant getCreatedAt() { return createdAt; }
    public List<BreakingChangeEntity> getBreakingChanges() { return breakingChanges; }
    public List<AdapterArtifactEntity> getArtifacts() { return artifacts; }
}
