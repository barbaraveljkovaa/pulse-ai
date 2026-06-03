package com.aiusage.tracking.controller.api;

import com.aiusage.tracking.config.OpenApiConfig;
import com.aiusage.tracking.dto.request.AiCompareRequest;
import com.aiusage.tracking.dto.response.AiCompareResponse;
import com.aiusage.tracking.security.ApiClientPrincipal;
import com.aiusage.tracking.service.AiCompareService;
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
public class AiCompareController {

    private final AiCompareService aiCompareService;

    public AiCompareController(AiCompareService aiCompareService) {
        this.aiCompareService = aiCompareService;
    }

    @PostMapping("/ai/compare")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Compare the same prompt across 2–3 models",
            description = "Runs chat/simulate per model and returns token counts plus estimated cost from your plan.")
    public AiCompareResponse compare(
            @AuthenticationPrincipal ApiClientPrincipal principal, @Valid @RequestBody AiCompareRequest body) {
        return aiCompareService.compare(principal, body);
    }
}
