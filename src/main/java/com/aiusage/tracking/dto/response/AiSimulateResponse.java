package com.aiusage.tracking.dto.response;

import java.util.UUID;

public record AiSimulateResponse(
        UUID usageLogId,
        String model,
        String operation,
        long promptTokens,
        long completionTokens,
        long totalTokens,
        String simulatedCompletion) {}
