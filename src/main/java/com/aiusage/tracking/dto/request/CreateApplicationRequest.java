package com.aiusage.tracking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateApplicationRequest(
        @NotBlank @Size(max = 255) @Schema(description = "Human-readable application name") String name,
        @Size(max = 2000) @Schema(description = "Optional description") String description,
        @Min(0) @Schema(description = "Monthly token quota (0 = unlimited)") long monthlyTokenQuota) {}
