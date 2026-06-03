package com.aiusage.tracking.repository;

import com.aiusage.tracking.domain.entity.AdminUserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminUserRepository extends JpaRepository<AdminUserEntity, UUID> {

    Optional<AdminUserEntity> findByEmailIgnoreCaseAndActiveIsTrue(String email);

    boolean existsByEmailIgnoreCase(String email);
}
