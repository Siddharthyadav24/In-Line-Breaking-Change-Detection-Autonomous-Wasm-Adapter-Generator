package com.apibridge.api.comparator;

import com.apibridge.api.model.*;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Schema;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class OpenApiComparator {
    private final ChangeExplanationProvider explanations;

    public OpenApiComparator(ChangeExplanationProvider explanations) {
        this.explanations = explanations;
    }

    public List<BreakingChange> compare(OpenAPI oldApi, OpenAPI newApi) {
        var changes = new ArrayList<BreakingChange>();
        var oldPaths = oldApi.getPaths() == null ? Map.<String, PathItem>of() : oldApi.getPaths();
        var newPaths = newApi.getPaths() == null ? Map.<String, PathItem>of() : newApi.getPaths();
        for (var path : oldPaths.keySet()) {
            if (!newPaths.containsKey(path)) {
                var operations = oldPaths.get(path).readOperationsMap();
                var movedOperations = 0;
                for (var operation : operations.entrySet()) {
                    var newPath = uniqueMovedPath(path, operation.getKey(), operation.getValue(), oldPaths, newPaths, oldApi.getComponents(), newApi.getComponents());
                    if (newPath != null) {
                        movedOperations++;
                        add(changes, Severity.HIGH, "PATH_CHANGED", operation.getKey().name() + " " + path + " → " + newPath,
                            path, newPath, "endpoint", .95, ChangeStatus.MANUAL_REVIEW_REQUIRED);
                    }
                }
                if (movedOperations < operations.size()) {
                    add(changes, Severity.CRITICAL, "ENDPOINT_REMOVED", "* " + path, path, "removed", "endpoint", .99, ChangeStatus.MANUAL_REVIEW_REQUIRED);
                }
                continue;
            }
            var oldOperations = oldPaths.get(path).readOperationsMap();
            var newOperations = newPaths.get(path).readOperationsMap();
            for (var operation : oldOperations.entrySet()) {
                var method = operation.getKey().name();
                compareOperation(path, method, operation.getValue(), newOperations.get(operation.getKey()),
                    oldApi.getComponents(), newApi.getComponents(), changes);
            }
        }
        return new ArrayList<>(changes.stream().collect(java.util.stream.Collectors.toMap(
            c -> c.changeType() + "|" + c.endpoint() + "|" + c.oldValue() + "|" + c.newValue(),
            c -> c, (first, ignored) -> first, LinkedHashMap::new)).values());
    }

    private String uniqueMovedPath(String oldPath, PathItem.HttpMethod method, Operation oldOperation,
                                   Map<String, PathItem> oldPaths, Map<String, PathItem> newPaths,
                                   Components oldComponents, Components newComponents) {
        var matches = new ArrayList<String>();
        for (var candidate : newPaths.entrySet()) {
            if (oldPaths.containsKey(candidate.getKey())) continue;
            var candidateOperation = candidate.getValue().readOperationsMap().get(method);
            if (candidateOperation != null && sameOperation(oldOperation, candidateOperation, oldComponents, newComponents)) {
                matches.add(candidate.getKey());
            }
        }
        return matches.size() == 1 ? matches.get(0) : null;
    }

    private boolean sameOperation(Operation first, Operation second, Components firstComponents, Components secondComponents) {
        if (first.getOperationId() != null && !first.getOperationId().isBlank()) {
            return first.getOperationId().equals(second.getOperationId());
        }
        return schemaSignature(requestSchema(first, firstComponents)).equals(schemaSignature(requestSchema(second, secondComponents)))
            && schemaSignature(responseSchema(first, firstComponents)).equals(schemaSignature(responseSchema(second, secondComponents)));
    }

    private String schemaSignature(Schema<?> schema) {
        if (schema == null) return "";
        var fields = new TreeMap<String, String>();
        props(schema).forEach((name, value) -> fields.put(name, type(value)));
        return type(schema) + fields + new TreeSet<>(schema.getRequired() == null ? List.of() : schema.getRequired());
    }

    private void compareOperation(String path, String method, Operation oldOp, Operation newOp,
                                  Components oldComponents, Components newComponents, List<BreakingChange> out) {
        if (newOp == null) {
            add(out, Severity.HIGH, "METHOD_REMOVED", method + " " + path, method, "removed", "operation", .98, ChangeStatus.MANUAL_REVIEW_REQUIRED);
            return;
        }
        var endpoint = method + " " + path;
        compareSchema(endpoint + " (request)", requestSchema(oldOp, oldComponents), requestSchema(newOp, newComponents), out, "request");
        compareSchema(endpoint + " (response)", responseSchema(oldOp, oldComponents), responseSchema(newOp, newComponents), out, "response");
    }

    private void compareSchema(String endpoint, Schema<?> oldSchema, Schema<?> newSchema,
                               List<BreakingChange> out, String area) {
        if (oldSchema == null || newSchema == null) return;
        var oldProps = props(oldSchema);
        var newProps = props(newSchema);
        var removed = new LinkedHashSet<>(oldProps.keySet());
        removed.removeAll(newProps.keySet());
        var added = new LinkedHashSet<>(newProps.keySet());
        added.removeAll(oldProps.keySet());
        for (var oldName : new ArrayList<>(removed)) {
            var rename = added.stream().filter(name -> sameType(oldProps.get(oldName), newProps.get(name))).findFirst();
            if (rename.isPresent()) {
                var newName = rename.get();
                added.remove(newName);
                removed.remove(oldName);
                var safe = "request".equals(area);
                add(out, Severity.HIGH, "FIELD_RENAMED", endpoint, oldName, newName, area, .94,
                    safe ? ChangeStatus.AUTO_FIXABLE : ChangeStatus.MANUAL_REVIEW_REQUIRED);
            }
        }
        for (var name : removed) {
            add(out, Severity.HIGH, "FIELD_REMOVED", endpoint, name, "removed", area, .92, ChangeStatus.MANUAL_REVIEW_REQUIRED);
        }
        var required = newSchema.getRequired() == null ? List.<String>of() : newSchema.getRequired();
        for (var name : added) {
            if (required.contains(name)) {
                add(out, Severity.CRITICAL, "REQUIRED_FIELD_ADDED", endpoint, "absent", name + " (required)", area, .98, ChangeStatus.MANUAL_REVIEW_REQUIRED);
            }
        }
        for (var name : oldProps.keySet()) {
            if (!newProps.containsKey(name)) continue;
            var oldField = oldProps.get(name);
            var newField = newProps.get(name);
            if (!Objects.equals(type(oldField), type(newField))) {
                var safe = "request".equals(area) && "integer".equals(type(oldField)) && "string".equals(type(newField));
                add(out, Severity.HIGH, "TYPE_CHANGED", endpoint, name + ": " + type(oldField), name + ": " + type(newField),
                    area, .97, safe ? ChangeStatus.AUTO_FIXABLE : ChangeStatus.MANUAL_REVIEW_REQUIRED);
            }
            var oldEnum = enumValues(oldField);
            var newEnum = enumValues(newField);
            for (var value : oldEnum) {
                if (!newEnum.contains(value)) {
                    add(out, Severity.HIGH, "ENUM_VALUE_REMOVED", endpoint, name + ": " + value, "removed", area, .95, ChangeStatus.MANUAL_REVIEW_REQUIRED);
                }
            }
        }
    }

    private Map<String, Schema> props(Schema<?> schema) {
        return schema.getProperties() == null ? Map.of() : schema.getProperties();
    }

    private String type(Schema<?> schema) {
        return schema == null ? "unknown" : schema.getType() == null ? "object" : schema.getType();
    }

    private boolean sameType(Schema<?> first, Schema<?> second) {
        return Objects.equals(type(first), type(second));
    }

    private Set<String> enumValues(Schema<?> schema) {
        return schema == null || schema.getEnum() == null ? Set.of() : new HashSet<>((Collection<String>) schema.getEnum());
    }

    private Schema<?> requestSchema(Operation operation, Components components) {
        if (operation.getRequestBody() == null || operation.getRequestBody().getContent() == null) return null;
        var mediaType = operation.getRequestBody().getContent().get("application/json");
        return mediaType == null ? null : resolve(mediaType.getSchema(), components);
    }

    private Schema<?> responseSchema(Operation operation, Components components) {
        if (operation.getResponses() == null) return null;
        var response = operation.getResponses().get("200");
        if (response == null || response.getContent() == null) return null;
        var mediaType = response.getContent().get("application/json");
        return mediaType == null ? null : resolve(mediaType.getSchema(), components);
    }

    private Schema<?> resolve(Schema<?> schema, Components components) {
        if (schema == null || schema.get$ref() == null || components == null || components.getSchemas() == null) return schema;
        var prefix = "#/components/schemas/";
        return schema.get$ref().startsWith(prefix)
            ? components.getSchemas().getOrDefault(schema.get$ref().substring(prefix.length()), schema)
            : schema;
    }

    private void add(List<BreakingChange> out, Severity severity, String type, String endpoint,
                     String oldValue, String newValue, String area, double confidence, ChangeStatus status) {
        var key = type + "\u0000" + endpoint + "\u0000" + oldValue + "\u0000" + newValue;
        if (out.stream().noneMatch(change -> (change.changeType() + "\u0000" + change.endpoint() + "\u0000"
            + change.oldValue() + "\u0000" + change.newValue()).equals(key))) {
            var explanation = explanations.explain(type, area, oldValue, newValue);
            out.add(new BreakingChange(UUID.randomUUID().toString(), severity, type, endpoint, oldValue, newValue,
                explanation.why(), explanation.recommendation(), confidence, status));
        }
    }
}
