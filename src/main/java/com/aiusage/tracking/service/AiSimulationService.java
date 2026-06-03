package com.aiusage.tracking.service;

import com.aiusage.tracking.dto.request.AiSimulateRequest;
import com.aiusage.tracking.dto.request.UsageIngestRequest;
import com.aiusage.tracking.dto.response.AiSimulateResponse;
import com.aiusage.tracking.dto.response.UsageLogResponse;
import com.aiusage.tracking.security.ApiClientPrincipal;
import com.aiusage.tracking.util.TokenCounter;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AiSimulationService {

    private static final String OPERATION = "ai.simulate";
    private static final int MAX_RESPONSE_CHARS = 8_000;

    private final UsageLogService usageLogService;

    public AiSimulationService(UsageLogService usageLogService) {
        this.usageLogService = usageLogService;
    }

    public AiSimulateResponse simulate(ApiClientPrincipal principal, AiSimulateRequest request) {
        long promptTokens = TokenCounter.estimateTokens(request.prompt());
        long maxCompletion = request.maxCompletionTokens() != null ? request.maxCompletionTokens() : 512L;
        String model = request.model() != null && !request.model().isBlank() ? request.model() : "simulated";

        SimulatedCompletionGenerator.GeneratedCompletion generated =
                SimulatedCompletionGenerator.generate(request.prompt(), model, maxCompletion);

        UsageIngestRequest ingest = new UsageIngestRequest(
                model,
                OPERATION,
                promptTokens,
                generated.completionTokens(),
                null,
                UUID.randomUUID().toString(),
                Map.of("simulated", true, "promptLength", request.prompt().length()),
                null);
        UsageLogResponse log = usageLogService.ingest(principal, ingest);
        return new AiSimulateResponse(
                log.id(),
                log.model(),
                log.operation(),
                log.promptTokens(),
                log.completionTokens(),
                log.totalTokens(),
                truncateForResponse(generated.text()));
    }

    private static String truncateForResponse(String text) {
        if (text.length() <= MAX_RESPONSE_CHARS) {
            return text;
        }
        return text.substring(0, MAX_RESPONSE_CHARS) + "…";
    }
}
