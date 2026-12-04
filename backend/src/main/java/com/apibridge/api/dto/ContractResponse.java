package com.apibridge.api.dto;

import com.apibridge.api.persistence.ApiContractEntity;
import com.apibridge.api.persistence.ContractFormat;
import com.apibridge.api.persistence.ContractType;
import java.time.Instant;

public record ContractResponse(String id, String projectId, String versionName, ContractType contractType,
                               ContractFormat format, Instant uploadedAt) {
    public static ContractResponse from(ApiContractEntity contract) {
        return new ContractResponse(contract.getId(), contract.getProject().getId(), contract.getVersionName(),
                contract.getContractType(), contract.getFormat(), contract.getUploadedAt());
    }
}
