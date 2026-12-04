package com.apibridge.api.service;

import com.apibridge.api.comparator.OpenApiComparator;
import com.apibridge.api.model.Analysis;
import com.apibridge.api.parser.OpenApiParserService;
import com.apibridge.api.repository.AnalysisRepository;
import java.time.Instant;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AnalysisService {
    private final OpenApiParserService parser; private final OpenApiComparator comparator; private final AnalysisRepository repository;
    public AnalysisService(OpenApiParserService parser, OpenApiComparator comparator, AnalysisRepository repository) { this.parser = parser; this.comparator = comparator; this.repository = repository; }
    public Analysis compare(String oldSpec, String newSpec) {
        return compare(oldSpec, newSpec, "Imported API Project", "Uploaded API contracts");
    }
    public Analysis compare(String oldSpec, String newSpec, String projectName, String projectDescription) {
        var oldApi = parser.parse(oldSpec); var newApi = parser.parse(newSpec);
        var analysis = new Analysis(UUID.randomUUID().toString(), Instant.now(), title(oldApi), title(newApi), comparator.compare(oldApi, newApi), oldSpec, newSpec);
        return repository.save(projectName, projectDescription, analysis);
    }
    public Analysis compareDemo() {
        try (InputStream oldSpec = resource("/samples/old-api.yaml"); InputStream newSpec = resource("/samples/new-api.yaml")) {
                return compare(new String(oldSpec.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8),
                    new String(newSpec.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8), "Demo API Project", "Bundled OpenAPI comparison examples");
        } catch (IOException exception) {
            throw new IllegalStateException("Bundled demo API contracts are unavailable", exception);
        }
    }
    public Analysis get(String id) { return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Analysis not found: " + id)); }
    public void saveArtifacts(String id, Map<String, String> artifacts) { repository.saveArtifacts(id, artifacts); }
    private String title(io.swagger.v3.oas.models.OpenAPI api) { return api.getInfo() == null ? "Untitled API" : api.getInfo().getTitle(); }
    private InputStream resource(String path) {
        var stream = AnalysisService.class.getResourceAsStream(path);
        if (stream == null) throw new IllegalStateException("Missing demo resource: " + path);
        return stream;
    }
}