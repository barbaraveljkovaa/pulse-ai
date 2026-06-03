package com.aiusage.tracking.repository;

import com.aiusage.tracking.domain.entity.SubscriptionPlanEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlanEntity, UUID> {

    Optional<SubscriptionPlanEntity> findByCodeIgnoreCaseAndActiveIsTrue(String code);

    List<SubscriptionPlanEntity> findByActiveIsTrueOrderByBasePriceCentsAsc();
}
