package com.aiusage.tracking.dto.request;

import java.util.UUID;
import jakarta.validation.constraints.NotNull;

public record BillingSimulateRequest(@NotNull UUID applicationId) {}
