package com.aiusage.tracking.service;

import com.aiusage.tracking.domain.entity.ApiKeyEntity;
import com.aiusage.tracking.domain.entity.ApplicationEntity;
import com.aiusage.tracking.domain.exception.ResourceNotFoundException;
import com.aiusage.tracking.dto.request.CreateApiKeyRequest;
import com.aiusage.tracking.dto.request.CreateApplicationRequest;
import com.aiusage.tracking.dto.response.ApplicationResponse;
import com.aiusage.tracking.dto.response.CreateApiKeyResponse;
import com.aiusage.tracking.repository.ApiKeyRepository;
import com.aiusage.tracking.repository.ApplicationRepository;
import com.aiusage.tracking.repository.SubscriptionPlanRepository;
import com.aiusage.tracking.util.ApiKeyGenerator;
import com.aiusage.tracking.util.KeyHashing;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationProvisioningService {

    private final ApplicationRepository applicationRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final BillingPeriodService billingPeriodService;
    private final SubscriptionPlanRepository subscriptionPlanRepository;

    public ApplicationProvisioningService(
            ApplicationRepository applicationRepository,
            ApiKeyRepository apiKeyRepository,
            BillingPeriodService billingPeriodService,
            SubscriptionPlanRepository subscriptionPlanRepository) {
        this.applicationRepository = applicationRepository;
        this.apiKeyRepository = apiKeyRepository;
        this.billingPeriodService = billingPeriodService;
        this.subscriptionPlanRepository = subscriptionPlanRepository;
    }

    @Transactional
    public ApplicationResponse createApplication(CreateApplicationRequest request) {
        Instant now = Instant.now();
        UUID id = UUID.randomUUID();
        ApplicationEntity entity = new ApplicationEntity(
                id,
                request.name(),
                request.description(),
                request.monthlyTokenQuota(),
                now,
                now,
                now,
                now);
        billingPeriodService.initializePeriod(entity, now);
        subscriptionPlanRepository
                .findByCodeIgnoreCaseAndActiveIsTrue("FREE")
                .ifPresent(plan -> {
                    entity.setSubscriptionPlan(plan);
                    entity.setMonthlyTokenQuota(plan.getMonthlyTokenQuota());
                });
        applicationRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional
    public CreateApiKeyResponse createApiKey(UUID applicationId, CreateApiKeyRequest request) {
        ApplicationEntity application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> ResourceNotFoundException.application(applicationId));
        Instant now = Instant.now();
        String plain = ApiKeyGenerator.generatePlainKey();
        ApiKeyEntity key = new ApiKeyEntity(
                UUID.randomUUID(),
                application,
                KeyHashing.sha256Hex(plain),
                request.name(),
                now,
                now);
        apiKeyRepository.save(key);
        return new CreateApiKeyResponse(
                key.getId(),
                key.getName(),
                plain,
                "Store this key securely; it will not be shown again.");
    }

    private static ApplicationResponse toResponse(ApplicationEntity entity) {
        return new ApplicationResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getMonthlyTokenQuota(),
                entity.getTokensConsumedInPeriod(),
                entity.getPeriodStart(),
                entity.getPeriodEnd(),
                entity.getCreatedAt());
    }
}
