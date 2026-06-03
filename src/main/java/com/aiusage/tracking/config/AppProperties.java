package com.aiusage.tracking.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Cors cors,
        Security security,
        Quota quota,
        Jwt jwt,
        Admin admin,
        Redis redis) {

    public record Cors(String[] allowedOrigins) {}

    public record Security(String internalSecret) {}

    public record Quota(
            boolean enforceOnIngest,
            @DefaultValue("0") long maxTokensPerWindow,
            @DefaultValue("PT1M") Duration tokenRateWindow) {}

    public record Jwt(
            String secret,
            @DefaultValue("PT8H") Duration expiration,
            @DefaultValue("ai-usage-admin") String issuer) {}

    public record Admin(
            @DefaultValue("admin@example.com") String bootstrapEmail,
            @DefaultValue("change-me-admin") String bootstrapPassword) {}

    public record Redis(
            boolean enabled,
            @DefaultValue("PT5M") Duration quotaCacheTtl,
            @DefaultValue("PT1H") Duration planCacheTtl) {}
}
