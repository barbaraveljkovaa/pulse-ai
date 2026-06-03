package com.aiusage.tracking.service.analytics;

import com.aiusage.tracking.dto.response.LiveAnalyticsEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Component
public class LiveAnalyticsPublisher {

    private static final Logger log = LoggerFactory.getLogger(LiveAnalyticsPublisher.class);

    private final AnalyticsSessionRegistry sessionRegistry;
    private final ObjectMapper objectMapper;

    public LiveAnalyticsPublisher(AnalyticsSessionRegistry sessionRegistry, ObjectMapper objectMapper) {
        this.sessionRegistry = sessionRegistry;
        this.objectMapper = objectMapper;
    }

    public void publishUsage(
            UUID applicationId,
            String model,
            String operation,
            long eventTokens,
            long tokensConsumedInPeriod,
            long monthlyTokenQuota,
            Instant recordedAt) {
        LiveAnalyticsEvent event = new LiveAnalyticsEvent(
                "USAGE",
                applicationId,
                model,
                operation,
                eventTokens,
                tokensConsumedInPeriod,
                monthlyTokenQuota,
                recordedAt);
        String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize analytics event", e);
            return;
        }
        TextMessage message = new TextMessage(payload);
        for (WebSocketSession session : sessionRegistry.sessionsFor(applicationId)) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(message);
                } catch (Exception ex) {
                    log.debug("Failed to push analytics to session {}", session.getId(), ex);
                }
            }
        }
    }
}
