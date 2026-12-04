package com.apibridge.api.repository;

import com.apibridge.api.model.Analysis;
import com.apibridge.api.persistence.AdapterArtifactEntity;
import com.apibridge.api.persistence.AnalysisEntity;
import com.apibridge.api.persistence.AnalysisJpaRepository;
import com.apibridge.api.persistence.ApiContractEntity;
import com.apibridge.api.persistence.ApiContractJpaRepository;
import com.apibridge.api.persistence.ApiProjectEntity;
import com.apibridge.api.persistence.ApiProjectJpaRepository;
import com.apibridge.api.persistence.BreakingChangeEntity;
import com.apibridge.api.persistence.ContractFormat;
import com.apibridge.api.persistence.ContractType;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AnalysisRepository {
    private final ApiProjectJpaRepository projects;
    private final ApiContractJpaRepository contracts;
    private final AnalysisJpaRepository analyses;

    public AnalysisRepository(ApiProjectJpaRepository projects, ApiContractJpaRepository contracts, AnalysisJpaRepository analyses) {
        this.projects = projects;
        this.contracts = contracts;
        this.analyses = analyses;
    }

    @Transactional
    public Analysis save(String projectName, String projectDescription, Analysis analysis) {
        var now = Instant.now();
        var project = projects.findByName(projectName).orElseGet(() -> projects.save(
                new ApiProjectEntity(UUID.randomUUID().toString(), projectName, projectDescription, now, now)));
        project.touch(now);
        projects.save(project);
        var oldContract = contracts.save(new ApiContractEntity(UUID.randomUUID().toString(), project, analysis.oldTitle(), ContractType.OLD,
                analysis.oldSpec(), format(analysis.oldSpec()), now));
        var newContract = contracts.save(new ApiContractEntity(UUID.randomUUID().toString(), project, analysis.newTitle(), ContractType.NEW,
                analysis.newSpec(), format(analysis.newSpec()), now));
        var entity = new AnalysisEntity(analysis.id(), project, oldContract, newContract, analysis.changes().size(),
                (int) analysis.autoFixable(), (int) analysis.manualReview(), analysis.createdAt());
        analysis.changes().forEach(change -> entity.getBreakingChanges().add(new BreakingChangeEntity(change.id(), entity, change)));
        analyses.save(entity);
        return analysis;
    }

    @Transactional(readOnly = true)
    public Optional<Analysis> findById(String id) { return analyses.findById(id).map(this::toDomain); }

    @Transactional
    public void saveArtifacts(String analysisId, Map<String, String> artifacts) {
        var analysis = analyses.findById(analysisId).orElseThrow(() -> new IllegalArgumentException("Analysis not found: " + analysisId));
        analysis.getArtifacts().add(new AdapterArtifactEntity(UUID.randomUUID().toString(), analysis,
                artifacts.get("javaSource"), artifacts.get("adapterJson"), artifacts.get("wasmTemplate"),
                artifacts.getOrDefault("buildInstructions", ""), Instant.now()));
        analyses.save(analysis);
    }

    @Transactional(readOnly = true)
    public List<ApiProjectEntity> findProjects() { return projects.findAll(); }
    @Transactional(readOnly = true)
    public ApiProjectEntity findProject(String id) { return projects.findById(id).orElseThrow(() -> new IllegalArgumentException("Project not found: " + id)); }
    @Transactional(readOnly = true)
    public List<ApiContractEntity> findContracts(String projectId) { findProject(projectId); return contracts.findByProjectIdOrderByUploadedAtDesc(projectId); }
    @Transactional(readOnly = true)
    public List<AnalysisEntity> findAnalyses(String projectId) { findProject(projectId); return analyses.findByProjectIdOrderByCreatedAtDesc(projectId); }
    @Transactional
    public ApiProjectEntity createProject(String name, String description) {
        if (projects.findByName(name).isPresent()) throw new IllegalArgumentException("Project already exists: " + name);
        var now = Instant.now();
        return projects.save(new ApiProjectEntity(UUID.randomUUID().toString(), name, description, now, now));
    }

    private Analysis toDomain(AnalysisEntity entity) {
        var changes = entity.getBreakingChanges().stream().map(BreakingChangeEntity::toDomain).toList();
        return new Analysis(entity.getId(), entity.getCreatedAt(), entity.getOldContract().getVersionName(),
                entity.getNewContract().getVersionName(), changes, entity.getOldContract().getOpenApiContent(), entity.getNewContract().getOpenApiContent());
    }

    private ContractFormat format(String content) { return content.trim().startsWith("{") ? ContractFormat.JSON : ContractFormat.YAML; }
}