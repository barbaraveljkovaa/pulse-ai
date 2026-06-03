package com.aiusage.tracking.service;

import com.aiusage.tracking.config.AppProperties;
import com.aiusage.tracking.domain.entity.ApiKeyEntity;
import com.aiusage.tracking.domain.entity.ApplicationEntity;
import com.aiusage.tracking.domain.entity.UsageLogEntity;
import com.aiusage.tracking.domain.exception.QuotaExceededException;
import com.aiusage.tracking.domain.exception.ResourceNotFoundException;
import com.aiusage.tracking.dto.request.UsageIngestRequest;
import com.aiusage.tracking.dto.response.UsageLogResponse;
import com.aiusage.tracking.mapper.UsageLogMapper;
import com.aiusage.tracking.service.analytics.LiveAnalyticsPublisher;
import com.aiusage.tracking.service.cache.UsageCacheService;
import com.aiusage.tracking.repository.ApiKeyRepository;
import com.aiusage.tracking.repository.ApplicationRepository;
import com.aiusage.tracking.repository.UsageLogRepository;
import com.aiusage.tracking.security.ApiClientPrincipal;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsageLogService {

    private final ApplicationRepository applicationRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final UsageLogRepository usageLogRepository;
    private final BillingPeriodService billingPeriodService;
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;
    private final UsageLogMapper usageLogMapper;
    private final TokenRateLimiter tokenRateLimiter;
    private final UsageCacheService usageCacheService;
    private final LiveAnalyticsPublisher liveAnalyticsPublisher;
    private final PlanPricingService planPricingService;

    public UsageLogService(
            ApplicationRepository applicationRepository,
            ApiKeyRepository apiKeyRepository,
            UsageLogRepository usageLogRepository,
            BillingPeriodService billingPeriodService,
            AppProperties appProperties,
            ObjectMapper objectMapper,
            UsageLogMapper usageLogMapper,
            TokenRateLimiter tokenRateLimiter,
            UsageCacheService usageCacheService,
            LiveAnalyticsPublisher liveAnalyticsPublisher,
            PlanPricingService planPricingService) {
        this.applicationRepository = applicationRepository;
        this.apiKeyRepository = apiKeyRepository;
        this.usageLogRepository = usageLogRepository;
        this.billingPeriodService = billingPeriodService;
        this.appProperties = appProperties;
        this.objectMapper = objectMapper;
        this.usageLogMapper = usageLogMapper;
        this.tokenRateLimiter = tokenRateLimiter;
        this.usageCacheService = usageCacheService;
        this.liveAnalyticsPublisher = liveAnalyticsPublisher;
        this.planPricingService = planPricingService;
    }

    @Transactional
    public UsageLogResponse ingest(ApiClientPrincipal principal, UsageIngestRequest request) {
        ApplicationEntity application = applicationRepository
                .findByIdForUpdate(principal.applicationId())
                .orElseThrow(() -> ResourceNotFoundException.application(principal.applicationId()));
        ApiKeyEntity apiKey = apiKeyRepository
                .findByIdWithApplication(principal.apiKeyId())
                .orElseThrow(() -> ResourceNotFoundException.apiKey(principal.apiKeyId()));
        if (!apiKey.getApplication().getId().equals(principal.applicationId())) {
            throw new AccessDeniedException("API key does not belong to application");
        }

        Instant now = Instant.now();
        billingPeriodService.alignToCurrentUtcMonth(application, now);

        long totalTokens = resolveTotalTokens(request);
        long prompt = request.promptTokens() == null ? 0 : request.promptTokens();
        long completion = request.completionTokens() == null ? 0 : request.completionTokens();

        if (appProperties.quota().enforceOnIngest() && application.getMonthlyTokenQuota() > 0) {
            long projected = application.getTokensConsumedInPeriod() + totalTokens;
            if (projected > application.getMonthlyTokenQuota()) {
                throw new QuotaExceededException(
                        "Monthly token quota exceeded. Remaining: "
                                + Math.max(
                                        0,
                                        application.getMonthlyTokenQuota()
                                                - application.getTokensConsumedInPeriod()));
            }
        }

        tokenRateLimiter.enforce(
                principal.applicationId(),
                totalTokens,
                appProperties.quota().maxTokensPerWindow(),
                appProperties.quota().tokenRateWindow());

        Instant recordedAt = request.recordedAt() != null ? request.recordedAt() : now;
        String metadataJson = serializeMetadata(request);

        UsageLogEntity log = new UsageLogEntity(
                UUID.randomUUID(),
                application,
                apiKey,
                request.model(),
                request.operation(),
                prompt,
                completion,
                totalTokens,
                request.externalRequestId(),
                metadataJson,
                recordedAt,
                now);
        usageLogRepository.save(log);

        application.setTokensConsumedInPeriod(application.getTokensConsumedInPeriod() + totalTokens);
        application.setUpdatedAt(now);
        applicationRepository.save(application);

        apiKey.setLastUsedAt(now);
        apiKey.setUpdatedAt(now);
        apiKeyRepository.save(apiKey);

        usageCacheService.evictQuota(principal.applicationId());
        liveAnalyticsPublisher.publishUsage(
                principal.applicationId(),
                log.getModel(),
                log.getOperation(),
                totalTokens,
                application.getTokensConsumedInPeriod(),
                application.getMonthlyTokenQuota(),
                recordedAt);

        int overage = planPricingService.pricingFor(principal.applicationId()).overageCentsPerMillionTokens();
        return usageLogMapper.toResponse(log, overage);
    }

    @Transactional(readOnly = true)
    public Page<UsageLogResponse> listLogs(ApiClientPrincipal principal, Pageable pageable) {
        int overage = planPricingService.pricingFor(principal.applicationId()).overageCentsPerMillionTokens();
        return usageLogRepository
                .findByApplicationIdOrderByRecordedAtDesc(principal.applicationId(), pageable)
                .map(entity -> usageLogMapper.toResponse(entity, overage));
    }

    private long resolveTotalTokens(UsageIngestRequest request) {
        if (request.totalTokens() != null) {
            return request.totalTokens();
        }
        long p = request.promptTokens() == null ? 0 : request.promptTokens();
        long c = request.completionTokens() == null ? 0 : request.completionTokens();
        return p + c;
    }

    private String serializeMetadata(UsageIngestRequest request) {
        if (request.metadata() == null || request.metadata().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(request.metadata());
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("metadata must be JSON-serializable", e);
        }
    }
}
