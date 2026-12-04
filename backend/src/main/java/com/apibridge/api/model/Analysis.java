package com.apibridge.api.model;

import java.time.Instant;
import java.util.List;

public record Analysis(String id, Instant createdAt, String oldTitle, String newTitle,
                       List<BreakingChange> changes, String oldSpec, String newSpec) {
    public long autoFixable() { return changes.stream().filter(c -> c.status() == ChangeStatus.AUTO_FIXABLE).count(); }
    public long manualReview() { return changes.stream().filter(c -> c.status() == ChangeStatus.MANUAL_REVIEW_REQUIRED).count(); }
}