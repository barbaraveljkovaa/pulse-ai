package com.aiusage.tracking.controller.internal;

import com.aiusage.tracking.config.OpenApiConfig;
import com.aiusage.tracking.dto.request.CreateApiKeyRequest;
import com.aiusage.tracking.dto.request.CreateApplicationRequest;
import com.aiusage.tracking.dto.response.ApplicationResponse;
import com.aiusage.tracking.dto.response.CreateApiKeyResponse;
import com.aiusage.tracking.service.ApplicationProvisioningService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1")
@SecurityRequirement(name = OpenApiConfig.INTERNAL_SCHEME)
public class InternalProvisioningController {

    private final ApplicationProvisioningService applicationProvisioningService;

    public InternalProvisioningController(ApplicationProvisioningService applicationProvisioningService) {
        this.applicationProvisioningService = applicationProvisioningService;
    }

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse createApplication(@Valid @RequestBody CreateApplicationRequest request) {
        return applicationProvisioningService.createApplication(request);
    }

    @PostMapping("/applications/{applicationId}/api-keys")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateApiKeyResponse createApiKey(
            @PathVariable UUID applicationId, @Valid @RequestBody CreateApiKeyRequest request) {
        return applicationProvisioningService.createApiKey(applicationId, request);
    }
}
