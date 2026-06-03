package com.aiusage.tracking.dto.response;

import java.time.Instant;
import java.util.UUID;

public record LiveAnalyticsEvent(
        String type,
        UUID applicationId,
        String model,
        String operation,
        long eventTokens,
        long tokensConsumedInPeriod,
        long monthlyTokenQuota,
        Instant recordedAt) {}
