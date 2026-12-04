package com.apibridge.api.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "adapter_artifacts")
public class AdapterArtifactEntity {
    @Id
    private String id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id", nullable = false)
    private AnalysisEntity analysis;
    @Column(name = "java_source", columnDefinition = "TEXT")
    private String javaSource;
    @Column(name = "json_mapping", columnDefinition = "TEXT")
    private String jsonMapping;
    @Column(name = "wasm_template", columnDefinition = "TEXT")
    private String wasmTemplate;
    @Column(name = "build_instructions", columnDefinition = "TEXT")
    private String buildInstructions;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AdapterArtifactEntity() {}

    public AdapterArtifactEntity(String id, AnalysisEntity analysis, String javaSource, String jsonMapping,
                                 String wasmTemplate, String buildInstructions, Instant createdAt) {
        this.id = id;
        this.analysis = analysis;
        this.javaSource = javaSource;
        this.jsonMapping = jsonMapping;
        this.wasmTemplate = wasmTemplate;
        this.buildInstructions = buildInstructions;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getJavaSource() { return javaSource; }
    public String getJsonMapping() { return jsonMapping; }
    public String getWasmTemplate() { return wasmTemplate; }
    public String getBuildInstructions() { return buildInstructions; }
    public Instant getCreatedAt() { return createdAt; }
}
