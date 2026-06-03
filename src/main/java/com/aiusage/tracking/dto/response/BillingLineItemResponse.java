package com.aiusage.tracking.dto.response;

public record BillingLineItemResponse(String description, long quantity, int amountCents) {}
