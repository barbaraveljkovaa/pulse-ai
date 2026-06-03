package com.aiusage.tracking.controller.admin;

import com.aiusage.tracking.dto.request.BillingSimulateRequest;
import com.aiusage.tracking.dto.response.BillingSimulationResponse;
import com.aiusage.tracking.service.BillingSimulationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/v1/billing")
public class AdminBillingController {

    private final BillingSimulationService billingSimulationService;

    public AdminBillingController(BillingSimulationService billingSimulationService) {
        this.billingSimulationService = billingSimulationService;
    }

    @PostMapping("/simulate")
    public BillingSimulationResponse simulate(@Valid @RequestBody BillingSimulateRequest request) {
        return billingSimulationService.simulate(request.applicationId());
    }
}
