package com.aiusage.tracking.dto.response;

import java.time.Instant;
import java.util.UUID;

public record UsageLogResponse(
        UUID id,
        String model,
        String operation,
        long promptTokens,
        long completionTokens,
        long totalTokens,
        double estimatedCostUsd,
        String externalRequestId,
        String metadataJson,
        Instant recordedAt) {}
