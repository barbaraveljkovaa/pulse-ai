package com.aiusage.tracking.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        String name,
        String description,
        long monthlyTokenQuota,
        long tokensConsumedInPeriod,
        Instant periodStart,
        Instant periodEnd,
        Instant createdAt) {}
