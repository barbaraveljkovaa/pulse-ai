package com.aiusage.tracking.dto.response;

public record ModelCompareResult(
        String model,
        String mode,
        long promptTokens,
        long completionTokens,
        long totalTokens,
        double estimatedCostUsd,
        String completionPreview) {}
