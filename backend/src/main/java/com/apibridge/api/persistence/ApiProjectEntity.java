package com.apibridge.api.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "api_projects")
public class ApiProjectEntity {
    @Id
    private String id;
    @Column(nullable = false, unique = true)
    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @OneToMany(mappedBy = "project")
    private List<ApiContractEntity> contracts = new ArrayList<>();
    @OneToMany(mappedBy = "project")
    private List<AnalysisEntity> analyses = new ArrayList<>();

    protected ApiProjectEntity() {}

    public ApiProjectEntity(String id, String name, String description, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<ApiContractEntity> getContracts() { return contracts; }
    public List<AnalysisEntity> getAnalyses() { return analyses; }
    public void touch(Instant timestamp) { updatedAt = timestamp; }
}
