package com.aiusage.tracking.service;

import com.aiusage.tracking.config.AppProperties;
import com.aiusage.tracking.domain.exception.QuotaExceededException;
import java.time.Duration;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

public class RedisTokenRateLimiter implements TokenRateLimiter {

    private static final String KEY_PREFIX = "ratelimit:tokens:";

    private static final DefaultRedisScript<Long> SLIDING_WINDOW_SCRIPT = new DefaultRedisScript<>(
            """
            local key = KEYS[1]
            local now = tonumber(ARGV[1])
            local windowMs = tonumber(ARGV[2])
            local maxTokens = tonumber(ARGV[3])
            local addTokens = tonumber(ARGV[4])
            local member = ARGV[5]
            local cutoff = now - windowMs
            redis.call('ZREMRANGEBYSCORE', key, 0, cutoff)
            local entries = redis.call('ZRANGE', key, 0, -1)
            local sum = 0
            for i, v in ipairs(entries) do
              local sep = string.find(v, ':', 1, true)
              if sep then
                sum = sum + tonumber(string.sub(v, sep + 1))
              end
            end
            if sum + addTokens > maxTokens then
              return 0
            end
            redis.call('ZADD', key, now, member)
            redis.call('PEXPIRE', key, windowMs)
            return 1
            """,
            Long.class);

    private final StringRedisTemplate redisTemplate;
    private final AppProperties appProperties;

    public RedisTokenRateLimiter(StringRedisTemplate redisTemplate, AppProperties appProperties) {
        this.redisTemplate = redisTemplate;
        this.appProperties = appProperties;
    }

    @Override
    public void enforce(UUID applicationId, long additionalTokens, long maxTokensPerWindow, Duration window) {
        if (maxTokensPerWindow <= 0 || additionalTokens <= 0 || window.isZero() || window.isNegative()) {
            return;
        }
        String key = KEY_PREFIX + applicationId;
        long now = System.currentTimeMillis();
        String member = now + ":" + additionalTokens + ":" + UUID.randomUUID();
        Long allowed = redisTemplate.execute(
                SLIDING_WINDOW_SCRIPT,
                java.util.List.of(key),
                String.valueOf(now),
                String.valueOf(window.toMillis()),
                String.valueOf(maxTokensPerWindow),
                String.valueOf(additionalTokens),
                member);
        if (allowed == null || allowed == 0L) {
            throw new QuotaExceededException(
                    "Token usage rate limit exceeded for the current window. Try again shortly.");
        }
    }
}
