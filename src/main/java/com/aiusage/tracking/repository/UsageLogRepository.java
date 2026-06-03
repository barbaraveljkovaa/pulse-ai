package com.aiusage.tracking.repository;

import com.aiusage.tracking.domain.entity.UsageLogEntity;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsageLogRepository extends JpaRepository<UsageLogEntity, UUID> {

    @EntityGraph(attributePaths = {"application", "apiKey"})
    Page<UsageLogEntity> findByApplicationIdOrderByRecordedAtDesc(UUID applicationId, Pageable pageable);
}
