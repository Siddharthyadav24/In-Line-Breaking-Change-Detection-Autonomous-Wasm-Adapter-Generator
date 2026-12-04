package com.apibridge.api.controller;

import com.apibridge.api.dto.*;
import com.apibridge.api.generator.AdapterGenerator;
import com.apibridge.api.model.Analysis;
import com.apibridge.api.service.*;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/analyses")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class AnalysisController {
    private final AnalysisService analyses; private final AdapterGenerator generator; private final JsonTransformationService transformer;
    public AnalysisController(AnalysisService analyses, AdapterGenerator generator, JsonTransformationService transformer) { this.analyses = analyses; this.generator = generator; this.transformer = transformer; }
    @PostMapping(value = "/compare", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AnalysisResponse compare(@RequestPart MultipartFile oldSpec, @RequestPart MultipartFile newSpec) throws Exception { return AnalysisResponse.from(analyses.compare(text(oldSpec), text(newSpec))); }
    @PostMapping(value = "/compare", consumes = MediaType.APPLICATION_JSON_VALUE)
    public AnalysisResponse comparePasted(@Valid @RequestBody CompareRequest request) { return AnalysisResponse.from(analyses.compare(request.oldSpec(), request.newSpec())); }
    @PostMapping("/demo") public AnalysisResponse demo() { return AnalysisResponse.from(analyses.compareDemo()); }
    @GetMapping("/{id}") public AnalysisResponse get(@PathVariable String id) { return AnalysisResponse.from(analyses.get(id)); }
    @GetMapping("/{id}/export") public AnalysisResponse export(@PathVariable String id) { return get(id); }
    @PostMapping("/{id}/adapter") public Map<String, String> adapter(@PathVariable String id) { var artifacts = generator.generate(analyses.get(id)); analyses.saveArtifacts(id, artifacts); return artifacts; }
    @PostMapping("/{id}/simulate") public SimulationResponse simulate(@PathVariable String id, @Valid @RequestBody SimulationRequest request) { try { analyses.get(id); return new SimulationResponse(true, transformer.transform(request.json()), java.util.List.of()); } catch (Exception e) { return new SimulationResponse(false, null, java.util.List.of(e.getMessage())); } }
    private String text(MultipartFile file) throws Exception { return new String(file.getBytes(), java.nio.charset.StandardCharsets.UTF_8); }
}