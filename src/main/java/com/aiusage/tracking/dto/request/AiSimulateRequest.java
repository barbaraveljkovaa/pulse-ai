package com.aiusage.tracking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiSimulateRequest(
        @NotBlank @Size(max = 100_000) @Schema(description = "User prompt text") String prompt,
        @Size(max = 255) @Schema(description = "Model label for usage logging") String model,
        @Min(1) @Max(16_384) @Schema(description = "Upper bound on simulated completion tokens") Integer maxCompletionTokens) {}
