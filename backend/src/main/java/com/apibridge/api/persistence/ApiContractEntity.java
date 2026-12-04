package com.apibridge.api.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "api_contracts")
public class ApiContractEntity {
    @Id
    private String id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private ApiProjectEntity project;
    @Column(name = "version_name", nullable = false)
    private String versionName;
    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type", nullable = false)
    private ContractType contractType;
    @Column(name = "openapi_content", nullable = false, columnDefinition = "TEXT")
    private String openApiContent;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractFormat format;
    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    protected ApiContractEntity() {}

    public ApiContractEntity(String id, ApiProjectEntity project, String versionName, ContractType contractType,
                             String openApiContent, ContractFormat format, Instant uploadedAt) {
        this.id = id;
        this.project = project;
        this.versionName = versionName;
        this.contractType = contractType;
        this.openApiContent = openApiContent;
        this.format = format;
        this.uploadedAt = uploadedAt;
    }

    public String getId() { return id; }
    public ApiProjectEntity getProject() { return project; }
    public String getVersionName() { return versionName; }
    public ContractType getContractType() { return contractType; }
    public String getOpenApiContent() { return openApiContent; }
    public ContractFormat getFormat() { return format; }
    public Instant getUploadedAt() { return uploadedAt; }
}
