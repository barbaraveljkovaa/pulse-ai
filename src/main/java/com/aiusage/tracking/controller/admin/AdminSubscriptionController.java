package com.aiusage.tracking.controller.admin;

import com.aiusage.tracking.dto.request.AssignSubscriptionRequest;
import com.aiusage.tracking.dto.response.SubscriptionPlanResponse;
import com.aiusage.tracking.service.SubscriptionPlanService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/v1")
public class AdminSubscriptionController {

    private final SubscriptionPlanService subscriptionPlanService;

    public AdminSubscriptionController(SubscriptionPlanService subscriptionPlanService) {
        this.subscriptionPlanService = subscriptionPlanService;
    }

    @GetMapping("/plans")
    public List<SubscriptionPlanResponse> listPlans() {
        return subscriptionPlanService.listActivePlans();
    }

    @PutMapping("/applications/{applicationId}/subscription")
    public SubscriptionPlanResponse assignPlan(
            @PathVariable UUID applicationId, @Valid @RequestBody AssignSubscriptionRequest request) {
        return subscriptionPlanService.assignPlan(applicationId, request.planCode());
    }
}
