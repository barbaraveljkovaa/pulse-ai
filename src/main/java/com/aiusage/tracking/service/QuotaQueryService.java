package com.aiusage.tracking.service;

import com.aiusage.tracking.domain.entity.ApplicationEntity;
import com.aiusage.tracking.domain.exception.ResourceNotFoundException;
import com.aiusage.tracking.dto.response.QuotaResponse;
import com.aiusage.tracking.repository.ApplicationRepository;
import com.aiusage.tracking.service.cache.UsageCacheService;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuotaQueryService {

    private final ApplicationRepository applicationRepository;
    private final BillingPeriodService billingPeriodService;
    private final UsageCacheService usageCacheService;
    private final PlanPricingService planPricingService;

    public QuotaQueryService(
            ApplicationRepository applicationRepository,
            BillingPeriodService billingPeriodService,
            UsageCacheService usageCacheService,
            PlanPricingService planPricingService) {
        this.applicationRepository = applicationRepository;
        this.billingPeriodService = billingPeriodService;
        this.usageCacheService = usageCacheService;
        this.planPricingService = planPricingService;
    }

    @Transactional
    public QuotaResponse forApplication(UUID applicationId) {
        return usageCacheService
                .getQuota(applicationId)
                .orElseGet(() -> loadAndCacheQuota(applicationId));
    }

    private QuotaResponse loadAndCacheQuota(UUID applicationId) {
        ApplicationEntity application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> ResourceNotFoundException.application(applicationId));
        billingPeriodService.alignToCurrentUtcMonth(application, Instant.now());
        QuotaResponse response = toResponse(application);
        usageCacheService.putQuota(applicationId, response);
        return response;
    }

    private QuotaResponse toResponse(ApplicationEntity application) {
        long quota = application.getMonthlyTokenQuota();
        boolean unlimited = quota <= 0;
        long consumed = application.getTokensConsumedInPeriod();
        long remaining = unlimited ? -1L : Math.max(0, quota - consumed);
        PlanPricingService.PricingContext pricing = planPricingService.pricingFor(application.getId());
        double periodCost =
                TokenCostEstimator.estimateCostUsd(consumed, pricing.overageCentsPerMillionTokens());
        return new QuotaResponse(
                quota,
                consumed,
                remaining,
                application.getPeriodStart(),
                application.getPeriodEnd(),
                unlimited,
                pricing.planCode(),
                pricing.overageCentsPerMillionTokens(),
                periodCost);
    }
}
