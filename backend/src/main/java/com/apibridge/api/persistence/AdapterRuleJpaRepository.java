package com.apibridge.api.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdapterRuleJpaRepository extends JpaRepository<AdapterRuleEntity, String> {
    List<AdapterRuleEntity> findByLegacyEndpointAndCurrentEndpointAndActiveTrue(String legacyEndpoint, String currentEndpoint);
}
