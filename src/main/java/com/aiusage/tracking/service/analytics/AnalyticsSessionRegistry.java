package com.aiusage.tracking.service.analytics;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

@Component
public class AnalyticsSessionRegistry {

    private final ConcurrentHashMap<UUID, CopyOnWriteArraySet<WebSocketSession>> sessionsByApplication =
            new ConcurrentHashMap<>();

    public void register(UUID applicationId, WebSocketSession session) {
        sessionsByApplication
                .computeIfAbsent(applicationId, id -> new CopyOnWriteArraySet<>())
                .add(session);
    }

    public void unregister(UUID applicationId, WebSocketSession session) {
        CopyOnWriteArraySet<WebSocketSession> sessions = sessionsByApplication.get(applicationId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                sessionsByApplication.remove(applicationId, sessions);
            }
        }
    }

    public Set<WebSocketSession> sessionsFor(UUID applicationId) {
        return sessionsByApplication.getOrDefault(applicationId, new CopyOnWriteArraySet<>());
    }
}
