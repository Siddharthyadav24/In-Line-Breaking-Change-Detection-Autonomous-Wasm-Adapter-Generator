package com.apibridge.api.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransformationEventJpaRepository extends JpaRepository<TransformationEventEntity, String> {
    List<TransformationEventEntity> findTop100ByOrderByCreatedAtDesc();
}
