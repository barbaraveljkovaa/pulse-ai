package com.aiusage.tracking.dto.response;

import java.util.UUID;

public record AiChatResponse(
        UUID usageLogId,
        String model,
        String operation,
        long promptTokens,
        long completionTokens,
        long totalTokens,
        double estimatedCostUsd,
        String completion,
        String mode) {}
