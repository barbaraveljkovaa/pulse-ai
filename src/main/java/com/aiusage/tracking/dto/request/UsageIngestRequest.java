package com.aiusage.tracking.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UsageIngestRequest(
        @Size(max = 255) @Schema(description = "Model identifier, e.g. gpt-4o") String model,
        @Size(max = 128) @Schema(description = "Logical operation name") String operation,
        @Min(0) @Schema(description = "Prompt tokens; used if totalTokens omitted") Long promptTokens,
        @Min(0) @Schema(description = "Completion tokens; used if totalTokens omitted") Long completionTokens,
        @Min(0) @Schema(description = "Total tokens; if set, overrides prompt+completion") Long totalTokens,
        @Size(max = 255) @Schema(description = "Id from upstream AI provider") String externalRequestId,
        @Schema(description = "Arbitrary structured metadata") Map<String, Object> metadata,
        @Schema(description = "When usage occurred; defaults to now") Instant recordedAt) {}
