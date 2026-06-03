package com.aiusage.tracking.security;

import com.aiusage.tracking.service.ApiKeyCredentialService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    public static final String API_KEY_HEADER = "X-API-Key";

    private final ApiKeyCredentialService apiKeyCredentialService;

    public ApiKeyAuthenticationFilter(ApiKeyCredentialService apiKeyCredentialService) {
        this.apiKeyCredentialService = apiKeyCredentialService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        if (!request.getRequestURI().startsWith(request.getContextPath() + "/api/v1")) {
            filterChain.doFilter(request, response);
            return;
        }
        String headerKey = request.getHeader(API_KEY_HEADER);
        if (headerKey == null || headerKey.isBlank()) {
            headerKey = extractBearer(request.getHeader(HttpHeaders.AUTHORIZATION));
        }
        if (headerKey == null || headerKey.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }
        var resolved = apiKeyCredentialService.resolveActiveKey(headerKey);
        if (resolved.isEmpty()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or inactive API key");
            return;
        }
        ApiClientPrincipal principal = resolved.get();
        var authentication = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_API_CLIENT")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }

    private static String extractBearer(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return null;
        }
        return authorization.substring(7).trim();
    }
}
