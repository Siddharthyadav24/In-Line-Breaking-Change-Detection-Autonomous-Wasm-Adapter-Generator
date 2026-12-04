package com.apibridge.api.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisJpaRepository extends JpaRepository<AnalysisEntity, String> {
    List<AnalysisEntity> findByProjectIdOrderByCreatedAtDesc(String projectId);
}
