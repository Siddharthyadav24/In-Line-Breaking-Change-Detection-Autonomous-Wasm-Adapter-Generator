package com.apibridge.api;

import static org.junit.jupiter.api.Assertions.*;

import com.apibridge.api.generator.AdapterGenerator;
import com.apibridge.api.model.Analysis;
import com.apibridge.api.model.BreakingChange;
import com.apibridge.api.model.ChangeStatus;
import com.apibridge.api.model.Severity;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;

class AdapterGeneratorTest {
    @Test
    void generatedJavaCompilesAndAppliesSafeRequestMappings() throws Exception {
        var changes = List.of(
            change("FIELD_RENAMED", "fullName", "displayName", ChangeStatus.AUTO_FIXABLE),
            change("TYPE_CHANGED", "age: integer", "age: string", ChangeStatus.AUTO_FIXABLE),
            change("REQUIRED_FIELD_ADDED", "absent", "email (required)", ChangeStatus.MANUAL_REVIEW_REQUIRED));
        var analysis = new Analysis("test", Instant.now(), "Legacy", "Current", changes, "", "");
        var artifacts = new AdapterGenerator().generate(analysis);
        assertEquals("2", artifacts.get("ruleCount"));
        assertEquals("1", artifacts.get("manualReviewCount"));
        assertTrue(artifacts.get("adapterJson").contains("manualReviewRequired"));

        var compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "A JDK compiler is required to validate generated Java.");
        var outputDirectory = Files.createTempDirectory("apibridge-generated-adapter");
        try {
            var sourceDirectory = outputDirectory.resolve(Path.of("com", "apibridge", "generated"));
            Files.createDirectories(sourceDirectory);
            var sourceFile = sourceDirectory.resolve("LegacyApiAdapter.java");
            Files.writeString(sourceFile, artifacts.get("javaSource"));
            var classpath = jacksonClasspath();
            assertEquals(0, compiler.run(null, null, null, "-classpath", classpath, "-d",
                outputDirectory.toString(), sourceFile.toString()));

            try (URLClassLoader loader = new URLClassLoader(new URL[] { outputDirectory.toUri().toURL() },
                    AdapterGeneratorTest.class.getClassLoader())) {
                var adapter = loader.loadClass("com.apibridge.generated.LegacyApiAdapter");
                var transformed = (String) adapter.getMethod("transform", String.class)
                    .invoke(null, "{\"fullName\":\"Ada\",\"age\":36}");
                var json = new ObjectMapper().readTree(transformed);
                assertEquals("Ada", json.path("displayName").asText());
                assertEquals("36", json.path("age").asText());
                assertFalse(json.has("fullName"));
            }
        } finally {
            try (var paths = Files.walk(outputDirectory)) {
                for (var path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }

    private BreakingChange change(String type, String oldValue, String newValue, ChangeStatus status) {
        return new BreakingChange(type, Severity.HIGH, type, "POST /users", oldValue, newValue,
            "Rule-based impact", "Review the mapping", .99, status);
    }

    private String jacksonClasspath() throws Exception {
        var classes = List.of(ObjectMapper.class, com.fasterxml.jackson.databind.JsonNode.class,
            com.fasterxml.jackson.databind.node.ObjectNode.class, com.fasterxml.jackson.core.JsonFactory.class,
            com.fasterxml.jackson.annotation.JsonInclude.class);
        return String.join(File.pathSeparator, classes.stream().map(type -> {
            try { return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString(); }
            catch (Exception exception) { throw new IllegalStateException(exception); }
        }).distinct().toList());
    }
}
