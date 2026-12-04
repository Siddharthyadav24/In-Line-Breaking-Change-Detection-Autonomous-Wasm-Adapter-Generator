package com.apibridge.api.service;

import com.apibridge.api.dto.*;
import com.apibridge.api.exception.CompatibilityException;
import com.apibridge.api.persistence.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserBridgeService {
    private final AdapterRuleService rules;
    private final UserService users;
    private final TransformationEventService events;
    private final ObjectMapper mapper;
    public UserBridgeService(AdapterRuleService rules, UserService users, TransformationEventService events, ObjectMapper mapper) { this.rules = rules; this.users = users; this.events = events; this.mapper = mapper; }
    @Transactional public UserResponse create(LegacyUserRequest request) {
        try {
            var original = mapper.writeValueAsString(request);
            ObjectNode transformed = mapper.createObjectNode();
            transformed.put("fullName", request.fullName());
            transformed.put("age", request.age());
            transformed.put("status", request.status());
            for (var rule : rules.activeRules()) apply(rule, transformed);
            var transformedJson = mapper.writeValueAsString(transformed);
            var current = new UserRequest(transformed.path("displayName").asText(), transformed.path("age").asText(), transformed.path("status").asText(), transformed.path("email").asText());
            var response = UserResponse.from(users.create(current));
            events.record(original, transformedJson, mapper.writeValueAsString(response), TransformationOutcome.SUCCESS, null);
            return response;
        } catch (CompatibilityException exception) {
            try { events.record(mapper.writeValueAsString(request), null, null, TransformationOutcome.REJECTED, exception.getMessage()); } catch (Exception ignored) { }
            throw exception;
        } catch (Exception exception) { throw new IllegalArgumentException("Could not transform legacy user request", exception); }
    }
    private void apply(AdapterRuleEntity rule, ObjectNode payload) {
        switch (rule.getRuleType()) {
            case FIELD_RENAME -> { if (payload.has(rule.getSourceField())) { payload.set(rule.getTargetField(), payload.get(rule.getSourceField())); payload.remove(rule.getSourceField()); } }
            case TYPE_CONVERSION -> { if (payload.has(rule.getSourceField())) payload.put(rule.getTargetField(), payload.get(rule.getSourceField()).asText()); }
            case DEFAULT_VALUE -> { if (!payload.has(rule.getTargetField())) payload.put(rule.getTargetField(), rule.getRuleValue()); }
            case ENUM_REJECTION -> { if (payload.path(rule.getSourceField()).asText().equals(rule.getRuleValue())) throw new CompatibilityException("ENUM_VALUE_REMOVED", "The legacy status 'trial' is not supported by the current Users API.", List.of("status=trial", "Allowed values: active, inactive")); }
            case MANUAL_REVIEW -> throw new CompatibilityException("MANUAL_REVIEW_REQUIRED", "This adapter rule requires manual review.", List.of(rule.getSourceField()));
        }
    }
}
