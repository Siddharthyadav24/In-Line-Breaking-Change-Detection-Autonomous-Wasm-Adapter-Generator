package com.apibridge.api;

import com.apibridge.api.comparator.OpenApiComparator;
import com.apibridge.api.comparator.RuleBasedChangeExplanationProvider;
import com.apibridge.api.parser.OpenApiParserService;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class OpenApiComparatorTest {
    @Test void detectsExpectedSampleChanges() throws Exception {
        var parser = new OpenApiParserService(); var comparator = new OpenApiComparator(new RuleBasedChangeExplanationProvider());
        var changes = comparator.compare(parser.parse(Files.readString(Path.of("../samples/old-api.yaml"))), parser.parse(Files.readString(Path.of("../samples/new-api.yaml"))));
        assertEquals(4, changes.size());
        assertTrue(changes.stream().anyMatch(c -> c.changeType().equals("FIELD_RENAMED")));
        assertTrue(changes.stream().anyMatch(c -> c.changeType().equals("TYPE_CHANGED")));
        assertTrue(changes.stream().anyMatch(c -> c.changeType().equals("ENUM_VALUE_REMOVED")));
        assertTrue(changes.stream().anyMatch(c -> c.changeType().equals("REQUIRED_FIELD_ADDED")));
        assertTrue(changes.stream().allMatch(c -> c.endpoint().startsWith("POST ")));
        assertTrue(changes.stream().filter(c -> c.changeType().equals("REQUIRED_FIELD_ADDED"))
            .allMatch(c -> c.status().name().equals("MANUAL_REVIEW_REQUIRED")));
    }

    @Test void detectsRemovedPathsOperationsAndResponseFields() throws Exception {
        var parser = new OpenApiParserService();
        var comparator = new OpenApiComparator(new RuleBasedChangeExplanationProvider());
        var oldApi = parser.parse("""
            openapi: 3.0.3
            info: {title: Old, version: 1.0.0}
            paths:
              /removed:
                get:
                  responses: {'200': {description: OK}}
              /users:
                get:
                  responses:
                    '200':
                      description: OK
                      content:
                        application/json:
                          schema: {type: object, properties: {name: {type: string}, id: {type: integer}}}
                post:
                  responses: {'200': {description: OK}}
            """);
        var newApi = parser.parse("""
            openapi: 3.0.3
            info: {title: New, version: 2.0.0}
            paths:
              /users:
                get:
                  responses:
                    '200':
                      description: OK
                      content:
                        application/json:
                          schema: {type: object, properties: {id: {type: integer}}}
            """);
        var changes = comparator.compare(oldApi, newApi);
        assertTrue(changes.stream().anyMatch(c -> c.changeType().equals("ENDPOINT_REMOVED")));
        assertTrue(changes.stream().anyMatch(c -> c.changeType().equals("METHOD_REMOVED") && c.endpoint().equals("POST /users")));
        assertTrue(changes.stream().anyMatch(c -> c.changeType().equals("FIELD_REMOVED")
            && c.endpoint().equals("GET /users (response)") && c.explanation().contains("response")));
    }

    @Test void detectsPathMovesWhenOperationIdentityIsStable() throws Exception {
        var parser = new OpenApiParserService();
        var comparator = new OpenApiComparator(new RuleBasedChangeExplanationProvider());
        var oldApi = parser.parse("""
            openapi: 3.0.3
            info: {title: Old, version: 1.0.0}
            paths:
              /v1/users:
                get:
                  operationId: listUsers
                  responses: {'200': {description: OK}}
            """);
        var newApi = parser.parse("""
            openapi: 3.0.3
            info: {title: New, version: 2.0.0}
            paths:
              /v2/users:
                get:
                  operationId: listUsers
                  responses: {'200': {description: OK}}
            """);
        var changes = comparator.compare(oldApi, newApi);
        assertTrue(changes.stream().anyMatch(c -> c.changeType().equals("PATH_CHANGED")
            && c.oldValue().equals("/v1/users") && c.newValue().equals("/v2/users")));
    }
}