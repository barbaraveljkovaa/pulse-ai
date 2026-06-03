package com.aiusage.tracking.service;

/**
 * Estimates variable usage cost from plan overage pricing (cents per million tokens).
 */
public final class TokenCostEstimator {

    private TokenCostEstimator() {}

    public static double estimateCostUsd(long totalTokens, int overageCentsPerMillionTokens) {
        if (totalTokens <= 0 || overageCentsPerMillionTokens <= 0) {
            return 0.0;
        }
        return (totalTokens / 1_000_000.0) * overageCentsPerMillionTokens / 100.0;
    }
}
