package com.aiusage.tracking.dto.response;

import java.time.Instant;

public record QuotaResponse(
        long monthlyTokenQuota,
        long tokensConsumedInPeriod,
        long tokensRemaining,
        Instant periodStart,
        Instant periodEnd,
        boolean unlimited,
        String planCode,
        int overageCentsPerMillionTokens,
        double estimatedPeriodCostUsd) {}
