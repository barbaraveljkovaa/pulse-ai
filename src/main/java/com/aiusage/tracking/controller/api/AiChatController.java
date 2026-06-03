package com.aiusage.tracking.controller.api;

import com.aiusage.tracking.config.OpenApiConfig;
import com.aiusage.tracking.dto.request.AiChatRequest;
import com.aiusage.tracking.dto.response.AiChatResponse;
import com.aiusage.tracking.security.ApiClientPrincipal;
import com.aiusage.tracking.service.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = OpenApiConfig.API_KEY_SCHEME)
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/ai/chat")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Playground chat with optional live providers",
            description =
                    "Calls OpenAI or Anthropic when the matching API key is supplied in the request body; "
                            + "otherwise falls back to simulated completion. Usage is always logged.")
    public AiChatResponse chat(
            @AuthenticationPrincipal ApiClientPrincipal principal, @Valid @RequestBody AiChatRequest body) {
        return aiChatService.chat(principal, body);
    }
}
