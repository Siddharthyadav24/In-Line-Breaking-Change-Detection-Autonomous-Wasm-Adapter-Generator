package com.apibridge.api.controller;

import com.apibridge.api.dto.AnalysisHistoryResponse;
import com.apibridge.api.dto.ContractResponse;
import com.apibridge.api.dto.CreateProjectRequest;
import com.apibridge.api.dto.ProjectResponse;
import com.apibridge.api.repository.AnalysisRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class ProjectController {
    private final AnalysisRepository repository;

    public ProjectController(AnalysisRepository repository) { this.repository = repository; }

    @PostMapping
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest request) {
        return ProjectResponse.from(repository.createProject(request.name(), request.description()));
    }

    @GetMapping
    public List<ProjectResponse> list() { return repository.findProjects().stream().map(ProjectResponse::from).toList(); }

    @GetMapping("/{id}")
    public ProjectResponse get(@PathVariable String id) { return ProjectResponse.from(repository.findProject(id)); }

    @GetMapping("/{id}/contracts")
    public List<ContractResponse> contracts(@PathVariable String id) { return repository.findContracts(id).stream().map(ContractResponse::from).toList(); }

    @GetMapping("/{id}/analyses")
    public List<AnalysisHistoryResponse> analyses(@PathVariable String id) {
        return repository.findAnalyses(id).stream().map(AnalysisHistoryResponse::from).toList();
    }
}
