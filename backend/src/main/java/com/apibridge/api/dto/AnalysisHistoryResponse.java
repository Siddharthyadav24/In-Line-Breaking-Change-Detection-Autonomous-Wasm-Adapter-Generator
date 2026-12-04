package com.apibridge.api.dto;

import com.apibridge.api.persistence.AnalysisEntity;
import java.time.Instant;

public record AnalysisHistoryResponse(String id, String projectId, String oldContractVersion, String newContractVersion,
                                      int totalFindings, int autoFixableCount, int manualReviewCount, Instant createdAt) {
    public static AnalysisHistoryResponse from(AnalysisEntity analysis) {
        return new AnalysisHistoryResponse(analysis.getId(), analysis.getProject().getId(),
                analysis.getOldContract().getVersionName(), analysis.getNewContract().getVersionName(),
                analysis.getTotalFindings(), analysis.getAutoFixableCount(), analysis.getManualReviewCount(), analysis.getCreatedAt());
    }
}
