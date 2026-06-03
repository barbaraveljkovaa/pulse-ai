package com.aiusage.tracking.websocket;

import com.aiusage.tracking.security.JwtService;
import com.aiusage.tracking.service.ApiKeyCredentialService;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

@Component
public class AnalyticsHandshakeInterceptor implements HandshakeInterceptor {

    public static final String APPLICATION_ID_ATTR = "applicationId";

    private final ApiKeyCredentialService apiKeyCredentialService;
    private final JwtService jwtService;

    public AnalyticsHandshakeInterceptor(
            ApiKeyCredentialService apiKeyCredentialService, JwtService jwtService) {
        this.apiKeyCredentialService = apiKeyCredentialService;
        this.jwtService = jwtService;
    }

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {
        if (!(request instanceof ServletServerHttpRequest servletRequest)) {
            return false;
        }
        String apiKey = servletRequest.getServletRequest().getParameter("apiKey");
        if (apiKey != null && !apiKey.isBlank()) {
            return apiKeyCredentialService
                    .resolveActiveKey(apiKey)
                    .map(principal -> {
                        attributes.put(APPLICATION_ID_ATTR, principal.applicationId());
                        return true;
                    })
                    .orElse(false);
        }
        String token = servletRequest.getServletRequest().getParameter("token");
        String applicationIdParam = servletRequest.getServletRequest().getParameter("applicationId");
        if (token != null && applicationIdParam != null) {
            return jwtService
                    .parseAdminToken(token)
                    .map(admin -> {
                        attributes.put(APPLICATION_ID_ATTR, UUID.fromString(applicationIdParam));
                        return true;
                    })
                    .orElse(false);
        }
        return false;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {}
}
