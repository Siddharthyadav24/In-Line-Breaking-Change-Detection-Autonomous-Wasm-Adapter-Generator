package com.apibridge.api.service;

import com.apibridge.api.dto.TransformationEventResponse;
import com.apibridge.api.persistence.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransformationEventService {
    private final TransformationEventJpaRepository events;
    public TransformationEventService(TransformationEventJpaRepository events) { this.events = events; }
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void record(String original, String transformed, String response, TransformationOutcome outcome, String reason) {
        events.save(new TransformationEventEntity(UUID.randomUUID().toString(), null, AdapterRuleService.LEGACY, AdapterRuleService.CURRENT, original, transformed, response, outcome, reason, Instant.now()));
    }
    @Transactional(readOnly = true) public List<TransformationEventResponse> recent() { return events.findTop100ByOrderByCreatedAtDesc().stream().map(TransformationEventResponse::from).toList(); }
}
