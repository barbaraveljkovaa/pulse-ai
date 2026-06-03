package com.aiusage.tracking.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BillingSimulationResponse(
        UUID invoiceId,
        UUID applicationId,
        String planCode,
        Instant periodStart,
        Instant periodEnd,
        long tokensBilled,
        int amountCents,
        String currency,
        String status,
        List<BillingLineItemResponse> lineItems) {}
