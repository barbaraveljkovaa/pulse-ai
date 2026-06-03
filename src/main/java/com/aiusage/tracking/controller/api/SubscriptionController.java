package com.aiusage.tracking.controller.api;

import com.aiusage.tracking.config.OpenApiConfig;
import com.aiusage.tracking.dto.response.SubscriptionPlanResponse;
import com.aiusage.tracking.security.ApiClientPrincipal;
import com.aiusage.tracking.service.SubscriptionPlanService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = OpenApiConfig.API_KEY_SCHEME)
public class SubscriptionController {

    private final SubscriptionPlanService subscriptionPlanService;

    public SubscriptionController(SubscriptionPlanService subscriptionPlanService) {
        this.subscriptionPlanService = subscriptionPlanService;
    }

    @GetMapping("/subscription")
    public SubscriptionPlanResponse currentPlan(@AuthenticationPrincipal ApiClientPrincipal principal) {
        return subscriptionPlanService.planForApplication(principal.applicationId());
    }
}
