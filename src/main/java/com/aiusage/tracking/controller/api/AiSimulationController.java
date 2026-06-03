package com.aiusage.tracking.controller.api;

import com.aiusage.tracking.config.OpenApiConfig;
import com.aiusage.tracking.dto.request.AiSimulateRequest;
import com.aiusage.tracking.dto.response.AiSimulateResponse;
import com.aiusage.tracking.security.ApiClientPrincipal;
import com.aiusage.tracking.service.AiSimulationService;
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
public class AiSimulationController {

    private final AiSimulationService aiSimulationService;

    public AiSimulationController(AiSimulationService aiSimulationService) {
        this.aiSimulationService = aiSimulationService;
    }

    @PostMapping("/ai/simulate")
    @ResponseStatus(HttpStatus.CREATED)
    public AiSimulateResponse simulate(
            @AuthenticationPrincipal ApiClientPrincipal principal, @Valid @RequestBody AiSimulateRequest body) {
        return aiSimulationService.simulate(principal, body);
    }
}
