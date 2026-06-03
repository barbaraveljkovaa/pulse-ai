package com.aiusage.tracking.config;

import com.aiusage.tracking.service.RedisTokenRateLimiter;
import com.aiusage.tracking.service.SlidingWindowTokenLimiter;
import com.aiusage.tracking.service.TokenRateLimiter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class TokenRateLimiterConfig {

    @Bean
    @Primary
    public TokenRateLimiter tokenRateLimiter(
            AppProperties appProperties, ObjectProvider<StringRedisTemplate> redisTemplateProvider) {
        if (appProperties.redis().enabled()) {
            StringRedisTemplate redis = redisTemplateProvider.getIfAvailable();
            if (redis != null) {
                return new RedisTokenRateLimiter(redis, appProperties);
            }
        }
        return new SlidingWindowTokenLimiter();
    }
}
