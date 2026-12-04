package com.apibridge.api.persistence;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "adapter_rules")
public class AdapterRuleEntity {
    @Id private String id;
    @Column(name = "legacy_endpoint", nullable = false) private String legacyEndpoint;
    @Column(name = "current_endpoint", nullable = false) private String currentEndpoint;
    @Enumerated(EnumType.STRING) @Column(name = "rule_type", nullable = false) private AdapterRuleType ruleType;
    @Column(name = "source_field") private String sourceField;
    @Column(name = "target_field") private String targetField;
    @Column(name = "rule_value") private String ruleValue;
    @Column(nullable = false) private boolean active;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected AdapterRuleEntity() {}
    public AdapterRuleEntity(String id, String legacyEndpoint, String currentEndpoint, AdapterRuleType ruleType, String sourceField, String targetField, String ruleValue, boolean active, Instant createdAt) {
        this.id = id; this.legacyEndpoint = legacyEndpoint; this.currentEndpoint = currentEndpoint; this.ruleType = ruleType; this.sourceField = sourceField; this.targetField = targetField; this.ruleValue = ruleValue; this.active = active; this.createdAt = createdAt;
    }
    public AdapterRuleType getRuleType() { return ruleType; }
    public String getSourceField() { return sourceField; }
    public String getTargetField() { return targetField; }
    public String getRuleValue() { return ruleValue; }
    public boolean isActive() { return active; }
}
