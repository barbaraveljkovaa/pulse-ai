package com.aiusage.tracking.service;

import com.aiusage.tracking.domain.entity.ApplicationEntity;
import com.aiusage.tracking.domain.entity.SubscriptionPlanEntity;
import com.aiusage.tracking.domain.exception.ResourceNotFoundException;
import com.aiusage.tracking.dto.response.SubscriptionPlanResponse;
import com.aiusage.tracking.repository.ApplicationRepository;
import com.aiusage.tracking.repository.SubscriptionPlanRepository;
import com.aiusage.tracking.service.cache.UsageCacheService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final ApplicationRepository applicationRepository;
    private final UsageCacheService usageCacheService;

    public SubscriptionPlanService(
            SubscriptionPlanRepository subscriptionPlanRepository,
            ApplicationRepository applicationRepository,
            UsageCacheService usageCacheService) {
        this.subscriptionPlanRepository = subscriptionPlanRepository;
        this.applicationRepository = applicationRepository;
        this.usageCacheService = usageCacheService;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlanResponse> listActivePlans() {
        return usageCacheService
                .getPlans()
                .orElseGet(() -> {
                    List<SubscriptionPlanResponse> plans = subscriptionPlanRepository.findByActiveIsTrueOrderByBasePriceCentsAsc().stream()
                            .map(SubscriptionPlanService::toResponse)
                            .toList();
                    usageCacheService.putPlans(plans);
                    return plans;
                });
    }

    @Transactional(readOnly = true)
    public SubscriptionPlanResponse planForApplication(UUID applicationId) {
        ApplicationEntity application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> ResourceNotFoundException.application(applicationId));
        SubscriptionPlanEntity plan = application.getSubscriptionPlan();
        if (plan == null) {
            return subscriptionPlanRepository
                    .findByCodeIgnoreCaseAndActiveIsTrue("FREE")
                    .map(SubscriptionPlanService::toResponse)
                    .orElseThrow(() -> new ResourceNotFoundException("Default FREE plan not found"));
        }
        return toResponse(plan);
    }

    @Transactional
    public SubscriptionPlanResponse assignPlan(UUID applicationId, String planCode) {
        ApplicationEntity application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> ResourceNotFoundException.application(applicationId));
        SubscriptionPlanEntity plan = subscriptionPlanRepository
                .findByCodeIgnoreCaseAndActiveIsTrue(planCode)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + planCode));
        application.setSubscriptionPlan(plan);
        application.setMonthlyTokenQuota(plan.getMonthlyTokenQuota());
        application.setUpdatedAt(Instant.now());
        applicationRepository.save(application);
        usageCacheService.evictQuota(applicationId);
        usageCacheService.evictPlans();
        return toResponse(plan);
    }

    private static SubscriptionPlanResponse toResponse(SubscriptionPlanEntity entity) {
        return new SubscriptionPlanResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getMonthlyTokenQuota(),
                entity.getBasePriceCents(),
                entity.getOverageCentsPerMillionTokens());
    }
}
