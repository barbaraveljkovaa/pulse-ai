package com.aiusage.tracking.config;

import com.aiusage.tracking.websocket.AnalyticsHandshakeInterceptor;
import com.aiusage.tracking.websocket.AnalyticsWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AnalyticsWebSocketHandler analyticsWebSocketHandler;
    private final AnalyticsHandshakeInterceptor analyticsHandshakeInterceptor;

    public WebSocketConfig(
            AnalyticsWebSocketHandler analyticsWebSocketHandler,
            AnalyticsHandshakeInterceptor analyticsHandshakeInterceptor) {
        this.analyticsWebSocketHandler = analyticsWebSocketHandler;
        this.analyticsHandshakeInterceptor = analyticsHandshakeInterceptor;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(analyticsWebSocketHandler, "/ws/analytics")
                .addInterceptors(analyticsHandshakeInterceptor)
                .setAllowedOrigins("*");
    }
}
