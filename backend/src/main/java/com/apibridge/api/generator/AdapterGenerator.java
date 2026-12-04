package com.apibridge.api.generator;

import com.apibridge.api.model.Analysis;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class AdapterGenerator {
    private final ObjectMapper mapper = new ObjectMapper();

    public Map<String, String> generate(Analysis analysis) {
        var mappings = new ArrayList<Map<String, Object>>();
        var manualReviewItems = new ArrayList<Map<String, Object>>();
        for (var c : analysis.changes()) {
            if (!isSupportedSafeMapping(c)) {
                var item = new LinkedHashMap<String, Object>();
                item.put("type", c.changeType());
                item.put("endpoint", c.endpoint());
                item.put("oldValue", c.oldValue());
                item.put("newValue", c.newValue());
                item.put("why", c.explanation());
                item.put("recommendedAction", c.suggestedSolution());
                item.put("status", "MANUAL_REVIEW_REQUIRED");
                manualReviewItems.add(item);
                continue;
            }
            var mapping = new LinkedHashMap<String, Object>();
            mapping.put("type", c.changeType());
            mapping.put("from", c.oldValue());
            mapping.put("to", c.newValue());
            mapping.put("endpoint", c.endpoint());
            mapping.put("safe", true);
            mappings.add(mapping);
        }
        var config = toJson(mappings, manualReviewItems);
        var java = javaSource(analysis);
        return Map.of("adapterJson", config, "javaSource", java, "ruleCount", Integer.toString(mappings.size()),
            "manualReviewCount", Integer.toString(manualReviewItems.size()),
            "limitations", "Generated Java requires Jackson Databind. Only reported safe field renames and integer-to-string conversions are applied; endpoint routing, required-field defaults, removed enums, and response adaptation require manual review.");
    }

    private boolean isSupportedSafeMapping(com.apibridge.api.model.BreakingChange change) {
        if (!change.status().name().equals("AUTO_FIXABLE")) return false;
        if (change.changeType().equals("FIELD_RENAMED")) return true;
        return change.changeType().equals("TYPE_CHANGED")
            && change.oldValue().endsWith(": integer") && change.newValue().endsWith(": string");
    }

    private String javaSource(Analysis analysis) {
        var statements = new StringBuilder();
        for (var change : analysis.changes()) {
            if (!isSupportedSafeMapping(change)) continue;
            if (change.changeType().equals("FIELD_RENAMED")) {
                statements.append("    if (root.has(\"").append(escape(change.oldValue())).append("\")) { root.set(\"")
                    .append(escape(change.newValue())).append("\", root.remove(\"").append(escape(change.oldValue()))
                    .append("\")); }\n");
            } else if (change.changeType().equals("TYPE_CHANGED")) {
                var field = change.oldValue().split(":", 2)[0];
                statements.append("    if (root.has(\"").append(escape(field)).append("\") && !root.get(\"")
                    .append(escape(field)).append("\").isNull()) root.put(\"").append(escape(field))
                    .append("\", root.get(\"").append(escape(field)).append("\").asText());\n");
            }
        }
        return "package com.apibridge.generated;\n\n"
            + "import com.fasterxml.jackson.databind.ObjectMapper;\n"
            + "import com.fasterxml.jackson.databind.node.ObjectNode;\n\n"
            + "public final class LegacyApiAdapter {\n"
            + "  private static final ObjectMapper MAPPER = new ObjectMapper();\n"
            + "  private LegacyApiAdapter() {}\n\n"
            + "  public static String transform(String requestJson) {\n"
            + "    try {\n"
            + "      var parsed = MAPPER.readTree(requestJson);\n"
            + "      if (!(parsed instanceof ObjectNode root)) throw new IllegalArgumentException(\"Expected a JSON object\");\n"
            + statements
            + "      return MAPPER.writeValueAsString(root);\n"
            + "    } catch (IllegalArgumentException exception) { throw exception; }\n"
            + "    catch (Exception exception) { throw new IllegalArgumentException(\"Invalid JSON request\", exception); }\n"
            + "  }\n"
            + "}\n";
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String toJson(List<Map<String, Object>> mappings, List<Map<String, Object>> manualReviewItems) {
        try {
            var document = new LinkedHashMap<String, Object>();
            document.put("name", "legacy-api-bridge");
            document.put("mappings", mappings);
            document.put("manualReviewRequired", manualReviewItems);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(document);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize adapter configuration", exception);
        }
    }
}