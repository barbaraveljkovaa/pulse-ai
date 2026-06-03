package com.aiusage.tracking.repository;

import com.aiusage.tracking.domain.entity.ApiKeyEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApiKeyRepository extends JpaRepository<ApiKeyEntity, UUID> {

    @EntityGraph(attributePaths = "application")
    Optional<ApiKeyEntity> findByKeyHashAndActiveIsTrue(String keyHash);

    @EntityGraph(attributePaths = "application")
    @Query("select k from ApiKeyEntity k where k.id = :id")
    Optional<ApiKeyEntity> findByIdWithApplication(@Param("id") UUID id);
}
