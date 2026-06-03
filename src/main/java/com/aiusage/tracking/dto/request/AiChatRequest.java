package com.aiusage.tracking.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiChatRequest(
        @NotBlank @Size(max = 100_000) @Schema(description = "User prompt") String prompt,
        @Size(max = 255) @Schema(description = "Model id sent to the provider") String model,
        @Min(1) @Max(16_384) @Schema(description = "Max completion tokens for live providers") Integer maxCompletionTokens,
        @Size(max = 512)
                @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
                @Schema(description = "OpenAI API key (optional; forwarded once, not stored)")
                String openaiApiKey,
        @Size(max = 512)
                @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
                @Schema(description = "Anthropic API key (optional; forwarded once, not stored)")
                String anthropicApiKey) {}
