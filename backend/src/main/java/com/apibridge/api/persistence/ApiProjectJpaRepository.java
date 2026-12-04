package com.apibridge.api.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiProjectJpaRepository extends JpaRepository<ApiProjectEntity, String> {
    Optional<ApiProjectEntity> findByName(String name);
}
