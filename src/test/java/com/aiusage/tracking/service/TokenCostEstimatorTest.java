package com.aiusage.tracking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TokenCostEstimatorTest {

    @Test
    void estimateCostUsd_usesOverageRate() {
        // 384 tokens at $3.50 / 1M (PRO plan) ≈ $0.001344
        double cost = TokenCostEstimator.estimateCostUsd(384, 350);
        assertEquals(0.001344, cost, 0.000001);
    }

    @Test
    void estimateCostUsd_freePlanZero() {
        assertEquals(0.0, TokenCostEstimator.estimateCostUsd(1000, 0));
    }
}
