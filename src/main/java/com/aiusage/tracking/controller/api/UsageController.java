package com.aiusage.tracking.controller.api;

import com.aiusage.tracking.config.OpenApiConfig;
import com.aiusage.tracking.dto.request.UsageIngestRequest;
import com.aiusage.tracking.dto.response.UsageLogResponse;
import com.aiusage.tracking.security.ApiClientPrincipal;
import com.aiusage.tracking.service.UsageLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = OpenApiConfig.API_KEY_SCHEME)
public class UsageController {

    private final UsageLogService usageLogService;

    public UsageController(UsageLogService usageLogService) {
        this.usageLogService = usageLogService;
    }

    @PostMapping("/usage/events")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Ingest usage from your AI application",
            description =
                    "Call after each LLM request with provider prompt_tokens and completion_tokens. "
                            + "Updates quota, history, and live analytics.")
    public UsageLogResponse ingestUsage(
            @AuthenticationPrincipal ApiClientPrincipal principal, @Valid @RequestBody UsageIngestRequest body) {
        return usageLogService.ingest(principal, body);
    }

    @GetMapping("/usage/logs")
    public Page<UsageLogResponse> listUsage(
            @AuthenticationPrincipal ApiClientPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        return usageLogService.listLogs(principal, pageable);
    }
}
