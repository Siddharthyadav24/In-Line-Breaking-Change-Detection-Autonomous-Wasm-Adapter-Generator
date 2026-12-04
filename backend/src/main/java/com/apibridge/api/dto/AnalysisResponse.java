package com.apibridge.api.dto;

import com.apibridge.api.model.Analysis;
import com.apibridge.api.model.BreakingChange;
import java.time.Instant;
import java.util.List;

public record AnalysisResponse(String id, Instant createdAt, String oldTitle, String newTitle,
                               List<BreakingChange> changes, long autoFixable, long manualReview) {
    public static AnalysisResponse from(Analysis a) { return new AnalysisResponse(a.id(), a.createdAt(), a.oldTitle(), a.newTitle(), a.changes(), a.autoFixable(), a.manualReview()); }
}