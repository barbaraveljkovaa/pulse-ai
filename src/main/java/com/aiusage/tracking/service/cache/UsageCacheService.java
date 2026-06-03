package com.aiusage.tracking.service.cache;

import com.aiusage.tracking.config.AppProperties;
import com.aiusage.tracking.dto.response.QuotaResponse;
import com.aiusage.tracking.dto.response.SubscriptionPlanResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class UsageCacheService {

    private static final String QUOTA_PREFIX = "cache:quota:";
    private static final String PLANS_KEY = "cache:plans:all";

    private final AppProperties appProperties;
    private final Optional<RedisTemplate<String, Object>> redisTemplate;

    public UsageCacheService(
            AppProperties appProperties,
            @Autowired(required = false) RedisTemplate<String, Object> redisTemplate) {
        this.appProperties = appProperties;
        this.redisTemplate = Optional.ofNullable(redisTemplate);
    }

    public Optional<QuotaResponse> getQuota(UUID applicationId) {
        if (!isRedisActive()) {
            return Optional.empty();
        }
        try {
            Object value = redisTemplate.get().opsForValue().get(QUOTA_PREFIX + applicationId);
            if (value instanceof QuotaResponse quota) {
                return Optional.of(quota);
            }
        } catch (Exception ex) {
            evictQuota(applicationId);
        }
        return Optional.empty();
    }

    public void putQuota(UUID applicationId, QuotaResponse quota) {
        if (!isRedisActive()) {
            return;
        }
        try {
            redisTemplate
                    .get()
                    .opsForValue()
                    .set(QUOTA_PREFIX + applicationId, quota, appProperties.redis().quotaCacheTtl());
        } catch (Exception ignored) {
            evictQuota(applicationId);
        }
    }

    public void evictQuota(UUID applicationId) {
        if (!isRedisActive()) {
            return;
        }
        redisTemplate.get().delete(QUOTA_PREFIX + applicationId);
    }

    @SuppressWarnings("unchecked")
    public Optional<List<SubscriptionPlanResponse>> getPlans() {
        if (!isRedisActive()) {
            return Optional.empty();
        }
        Object value = redisTemplate.get().opsForValue().get(PLANS_KEY);
        if (value instanceof List<?> list) {
            return Optional.of((List<SubscriptionPlanResponse>) list);
        }
        return Optional.empty();
    }

    public void putPlans(List<SubscriptionPlanResponse> plans) {
        if (!isRedisActive()) {
            return;
        }
        redisTemplate.get().opsForValue().set(PLANS_KEY, plans, appProperties.redis().planCacheTtl());
    }

    public void evictPlans() {
        if (!isRedisActive()) {
            return;
        }
        redisTemplate.get().delete(PLANS_KEY);
    }

    private boolean isRedisActive() {
        return appProperties.redis().enabled() && redisTemplate.isPresent();
    }
}
