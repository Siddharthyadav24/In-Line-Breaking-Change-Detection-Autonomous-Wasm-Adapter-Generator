package com.apibridge.api.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiContractJpaRepository extends JpaRepository<ApiContractEntity, String> {
    List<ApiContractEntity> findByProjectIdOrderByUploadedAtDesc(String projectId);
}
