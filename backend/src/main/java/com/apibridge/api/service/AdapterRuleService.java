package com.apibridge.api.service;

import com.apibridge.api.persistence.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdapterRuleService implements ApplicationRunner {
    static final String LEGACY = "/api/bridge/v1/users";
    static final String CURRENT = "/api/v2/users";
    private final AdapterRuleJpaRepository rules;
    public AdapterRuleService(AdapterRuleJpaRepository rules) { this.rules = rules; }
    @Override @Transactional public void run(ApplicationArguments arguments) {
        if (rules.findByLegacyEndpointAndCurrentEndpointAndActiveTrue(LEGACY, CURRENT).isEmpty()) {
            var now = Instant.now();
            rules.saveAll(List.of(
                rule(AdapterRuleType.FIELD_RENAME, "fullName", "displayName", null, now),
                rule(AdapterRuleType.TYPE_CONVERSION, "age", "age", "integer-to-string", now),
                rule(AdapterRuleType.DEFAULT_VALUE, "email", "email", "migration@example.com", now),
                rule(AdapterRuleType.ENUM_REJECTION, "status", "status", "trial", now)
            ));
        }
    }
    @Transactional(readOnly = true) public List<AdapterRuleEntity> activeRules() { return rules.findByLegacyEndpointAndCurrentEndpointAndActiveTrue(LEGACY, CURRENT); }
    private AdapterRuleEntity rule(AdapterRuleType type, String source, String target, String value, Instant now) { return new AdapterRuleEntity(UUID.randomUUID().toString(), LEGACY, CURRENT, type, source, target, value, true, now); }
}
