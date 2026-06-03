package com.aiusage.tracking.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record AiCompareRequest(
        @NotBlank @Size(max = 100_000) String prompt,
        @NotEmpty @Size(min = 2, max = 3) @Schema(description = "Two or three model ids to compare") List<@NotBlank @Size(max = 255) String> models,
        @Min(1) @Max(4096) Integer maxCompletionTokens,
        @Size(max = 512) @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String openaiApiKey,
        @Size(max = 512) @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String anthropicApiKey) {}
