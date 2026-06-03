package com.aiusage.tracking.websocket;

import com.aiusage.tracking.service.analytics.AnalyticsSessionRegistry;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class AnalyticsWebSocketHandler extends TextWebSocketHandler {

    private final AnalyticsSessionRegistry sessionRegistry;

    public AnalyticsWebSocketHandler(AnalyticsSessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        UUID applicationId = (UUID) session.getAttributes().get(AnalyticsHandshakeInterceptor.APPLICATION_ID_ATTR);
        if (applicationId == null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        sessionRegistry.register(applicationId, session);
        session.sendMessage(new org.springframework.web.socket.TextMessage(
                "{\"type\":\"CONNECTED\",\"applicationId\":\"" + applicationId + "\"}"));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        UUID applicationId = (UUID) session.getAttributes().get(AnalyticsHandshakeInterceptor.APPLICATION_ID_ATTR);
        if (applicationId != null) {
            sessionRegistry.unregister(applicationId, session);
        }
    }
}
