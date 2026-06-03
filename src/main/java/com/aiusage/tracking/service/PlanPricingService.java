package com.aiusage.tracking.service;

import com.aiusage.tracking.domain.entity.ApplicationEntity;
import com.aiusage.tracking.domain.entity.SubscriptionPlanEntity;
import com.aiusage.tracking.domain.exception.ResourceNotFoundException;
import com.aiusage.tracking.repository.ApplicationRepository;
import com.aiusage.tracking.repository.SubscriptionPlanRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanPricingService {

    private static final String DEFAULT_PLAN_CODE = "FREE";

    private final ApplicationRepository applicationRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;

    public PlanPricingService(
            ApplicationRepository applicationRepository, SubscriptionPlanRepository subscriptionPlanRepository) {
        this.applicationRepository = applicationRepository;
        this.subscriptionPlanRepository = subscriptionPlanRepository;
    }

    @Transactional(readOnly = true)
    public PricingContext pricingFor(UUID applicationId) {
        ApplicationEntity application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> ResourceNotFoundException.application(applicationId));
        SubscriptionPlanEntity plan = application.getSubscriptionPlan();
        if (plan == null) {
            plan = subscriptionPlanRepository
                    .findByCodeIgnoreCaseAndActiveIsTrue(DEFAULT_PLAN_CODE)
                    .orElse(null);
        }
        if (plan == null) {
            return new PricingContext("NONE", 0, 0);
        }
        return new PricingContext(plan.getCode(), plan.getOverageCentsPerMillionTokens(), plan.getBasePriceCents());
    }

    public record PricingContext(String planCode, int overageCentsPerMillionTokens, int basePriceCents) {}
}
