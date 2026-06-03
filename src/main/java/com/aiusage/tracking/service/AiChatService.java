package com.aiusage.tracking.service;

import com.aiusage.tracking.domain.exception.ProviderException;
import com.aiusage.tracking.dto.request.AiChatRequest;
import com.aiusage.tracking.dto.request.AiSimulateRequest;
import com.aiusage.tracking.dto.request.UsageIngestRequest;
import com.aiusage.tracking.dto.response.AiChatResponse;
import com.aiusage.tracking.dto.response.AiSimulateResponse;
import com.aiusage.tracking.dto.response.UsageLogResponse;
import com.aiusage.tracking.security.ApiClientPrincipal;
import com.aiusage.tracking.service.provider.AnthropicChatClient;
import com.aiusage.tracking.service.provider.LlmChatResult;
import com.aiusage.tracking.service.provider.LlmProvider;
import com.aiusage.tracking.service.provider.ModelRouting;
import com.aiusage.tracking.service.provider.OpenAiChatClient;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);
    private static final String LIVE_OPERATION = "ai.chat.live";

    private final OpenAiChatClient openAiChatClient;
    private final AnthropicChatClient anthropicChatClient;
    private final AiSimulationService aiSimulationService;
    private final UsageLogService usageLogService;
    private final PlanPricingService planPricingService;

    public AiChatService(
            OpenAiChatClient openAiChatClient,
            AnthropicChatClient anthropicChatClient,
            AiSimulationService aiSimulationService,
            UsageLogService usageLogService,
            PlanPricingService planPricingService) {
        this.openAiChatClient = openAiChatClient;
        this.anthropicChatClient = anthropicChatClient;
        this.aiSimulationService = aiSimulationService;
        this.usageLogService = usageLogService;
        this.planPricingService = planPricingService;
    }

    public AiChatResponse chat(ApiClientPrincipal principal, AiChatRequest request) {
        String model = request.model() != null && !request.model().isBlank() ? request.model() : "simulated";
        int maxCompletion = request.maxCompletionTokens() != null ? request.maxCompletionTokens() : 512;
        LlmProvider provider = ModelRouting.providerFor(model);

        if (ModelRouting.canUseLiveProvider(provider, request.openaiApiKey(), request.anthropicApiKey())) {
            try {
                return chatLive(principal, request, model, maxCompletion, provider);
            } catch (ProviderException ex) {
                log.warn("Live provider {} failed for model {}, falling back to simulate: {}", provider, model, ex.getMessage());
            }
        }

        return chatSimulated(principal, request, model, maxCompletion);
    }

    private AiChatResponse chatLive(
            ApiClientPrincipal principal, AiChatRequest request, String model, int maxCompletion, LlmProvider provider) {
        LlmChatResult result =
                switch (provider) {
                    case OPENAI -> openAiChatClient.chat(
                            request.openaiApiKey().strip(), model, request.prompt(), maxCompletion);
                    case ANTHROPIC -> anthropicChatClient.chat(
                            request.anthropicApiKey().strip(), model, request.prompt(), maxCompletion);
                    case UNSUPPORTED -> throw new ProviderException("Model does not support a live provider");
                };

        UsageIngestRequest ingest = new UsageIngestRequest(
                model,
                LIVE_OPERATION,
                result.promptTokens(),
                result.completionTokens(),
                null,
                result.externalRequestId(),
                Map.of("live", true, "provider", provider.name()),
                null);
        UsageLogResponse log = usageLogService.ingest(principal, ingest);
        return new AiChatResponse(
                log.id(),
                log.model(),
                log.operation(),
                log.promptTokens(),
                log.completionTokens(),
                log.totalTokens(),
                log.estimatedCostUsd(),
                result.completionText(),
                "live");
    }

    private AiChatResponse chatSimulated(
            ApiClientPrincipal principal, AiChatRequest request, String model, int maxCompletion) {
        AiSimulateResponse simulated = aiSimulationService.simulate(
                principal, new AiSimulateRequest(request.prompt(), model, maxCompletion));
        int overage = planPricingService.pricingFor(principal.applicationId()).overageCentsPerMillionTokens();
        double cost = TokenCostEstimator.estimateCostUsd(simulated.totalTokens(), overage);
        return new AiChatResponse(
                simulated.usageLogId(),
                simulated.model(),
                simulated.operation(),
                simulated.promptTokens(),
                simulated.completionTokens(),
                simulated.totalTokens(),
                cost,
                simulated.simulatedCompletion(),
                "simulated");
    }
}
