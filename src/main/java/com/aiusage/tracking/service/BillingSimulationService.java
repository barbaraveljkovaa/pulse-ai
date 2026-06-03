package com.aiusage.tracking.service;

import com.aiusage.tracking.domain.entity.ApplicationEntity;
import com.aiusage.tracking.domain.entity.BillingInvoiceEntity;
import com.aiusage.tracking.domain.entity.SubscriptionPlanEntity;
import com.aiusage.tracking.domain.exception.ResourceNotFoundException;
import com.aiusage.tracking.dto.response.BillingLineItemResponse;
import com.aiusage.tracking.dto.response.BillingSimulationResponse;
import com.aiusage.tracking.repository.ApplicationRepository;
import com.aiusage.tracking.repository.BillingInvoiceRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingSimulationService {

    private static final String STATUS_SIMULATED = "SIMULATED";

    private final ApplicationRepository applicationRepository;
    private final BillingInvoiceRepository billingInvoiceRepository;
    private final BillingPeriodService billingPeriodService;
    private final ObjectMapper objectMapper;

    public BillingSimulationService(
            ApplicationRepository applicationRepository,
            BillingInvoiceRepository billingInvoiceRepository,
            BillingPeriodService billingPeriodService,
            ObjectMapper objectMapper) {
        this.applicationRepository = applicationRepository;
        this.billingInvoiceRepository = billingInvoiceRepository;
        this.billingPeriodService = billingPeriodService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public BillingSimulationResponse simulate(UUID applicationId) {
        ApplicationEntity application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> ResourceNotFoundException.application(applicationId));
        billingPeriodService.alignToCurrentUtcMonth(application, Instant.now());

        SubscriptionPlanEntity plan = application.getSubscriptionPlan();
        String planCode = plan != null ? plan.getCode() : "FREE";
        int basePrice = plan != null ? plan.getBasePriceCents() : 0;
        int overagePerMillion = plan != null ? plan.getOverageCentsPerMillionTokens() : 0;
        long included = plan != null ? plan.getMonthlyTokenQuota() : application.getMonthlyTokenQuota();

        long consumed = application.getTokensConsumedInPeriod();
        long overageTokens = Math.max(0, consumed - included);
        int overageCents = (int) Math.min(
                Integer.MAX_VALUE, (overageTokens * overagePerMillion) / 1_000_000L);
        int totalCents = basePrice + overageCents;

        List<BillingLineItemResponse> lineItems = new ArrayList<>();
        lineItems.add(new BillingLineItemResponse("Base subscription (" + planCode + ")", 1, basePrice));
        if (overageTokens > 0) {
            lineItems.add(new BillingLineItemResponse(
                    "Token overage (" + overageTokens + " tokens)", overageTokens, overageCents));
        }

        Instant now = Instant.now();
        String lineItemsJson = serializeLineItems(lineItems);
        BillingInvoiceEntity invoice = new BillingInvoiceEntity(
                UUID.randomUUID(),
                application,
                application.getPeriodStart(),
                application.getPeriodEnd(),
                consumed,
                totalCents,
                "USD",
                STATUS_SIMULATED,
                lineItemsJson,
                now);
        billingInvoiceRepository.save(invoice);

        return new BillingSimulationResponse(
                invoice.getId(),
                applicationId,
                planCode,
                application.getPeriodStart(),
                application.getPeriodEnd(),
                consumed,
                totalCents,
                "USD",
                STATUS_SIMULATED,
                lineItems);
    }

    private String serializeLineItems(List<BillingLineItemResponse> lineItems) {
        try {
            return objectMapper.writeValueAsString(lineItems);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize line items", e);
        }
    }
}
