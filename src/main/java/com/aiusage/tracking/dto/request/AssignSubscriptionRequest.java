package com.aiusage.tracking.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AssignSubscriptionRequest(@NotBlank String planCode) {}
