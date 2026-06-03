package com.aiusage.tracking.service;

import com.aiusage.tracking.dto.request.AiChatRequest;
import com.aiusage.tracking.dto.request.AiCompareRequest;
import com.aiusage.tracking.dto.response.AiChatResponse;
import com.aiusage.tracking.dto.response.AiCompareResponse;
import com.aiusage.tracking.dto.response.ModelCompareResult;
import com.aiusage.tracking.security.ApiClientPrincipal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AiCompareService {

    private static final int PREVIEW_LENGTH = 160;

    private final AiChatService aiChatService;
    private final PlanPricingService planPricingService;

    public AiCompareService(AiChatService aiChatService, PlanPricingService planPricingService) {
        this.aiChatService = aiChatService;
        this.planPricingService = planPricingService;
    }

    public AiCompareResponse compare(ApiClientPrincipal principal, AiCompareRequest request) {
        PlanPricingService.PricingContext pricing = planPricingService.pricingFor(principal.applicationId());
        int maxCompletion = request.maxCompletionTokens() != null ? request.maxCompletionTokens() : 512;

        List<ModelCompareResult> results = new ArrayList<>();
        for (String model : request.models()) {
            AiChatResponse chat = aiChatService.chat(
                    principal,
                    new AiChatRequest(
                            request.prompt(),
                            model,
                            maxCompletion,
                            request.openaiApiKey(),
                            request.anthropicApiKey()));
            double costUsd = TokenCostEstimator.estimateCostUsd(chat.totalTokens(), pricing.overageCentsPerMillionTokens());
            results.add(new ModelCompareResult(
                    chat.model(),
                    chat.mode(),
                    chat.promptTokens(),
                    chat.completionTokens(),
                    chat.totalTokens(),
                    costUsd,
                    preview(chat.completion())));
        }

        results.sort(Comparator.comparingDouble(ModelCompareResult::estimatedCostUsd)
                .thenComparingLong(ModelCompareResult::totalTokens));

        String cheapest = results.isEmpty() ? null : results.getFirst().model();

        return new AiCompareResponse(
                request.prompt(), pricing.planCode(), pricing.overageCentsPerMillionTokens(), results, cheapest);
    }

    private static String preview(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String oneLine = text.replace('\n', ' ').strip();
        if (oneLine.length() <= PREVIEW_LENGTH) {
            return oneLine;
        }
        return oneLine.substring(0, PREVIEW_LENGTH - 1) + "…";
    }
}
