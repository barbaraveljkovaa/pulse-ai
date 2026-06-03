package com.aiusage.tracking.dto.response;

import java.util.UUID;

public record SubscriptionPlanResponse(
        UUID id,
        String code,
        String name,
        String description,
        long monthlyTokenQuota,
        int basePriceCents,
        int overageCentsPerMillionTokens) {}
