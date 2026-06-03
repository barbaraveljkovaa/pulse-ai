package com.aiusage.tracking.interceptor;

import com.aiusage.tracking.dto.response.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiRequestValidationInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    public ApiRequestValidationInterceptor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler)
            throws IOException {
        String method = request.getMethod();
        if (!"POST".equalsIgnoreCase(method)
                && !"PUT".equalsIgnoreCase(method)
                && !"PATCH".equalsIgnoreCase(method)) {
            return true;
        }
        String contentType = request.getContentType();
        if (!isJsonContentType(contentType)) {
            writeError(
                    response,
                    HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "Unsupported Media Type",
                    "Content-Type must be application/json",
                    request.getRequestURI());
            return false;
        }
        long length = request.getContentLengthLong();
        if (length == 0L) {
            writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Bad Request",
                    "Request body must not be empty",
                    request.getRequestURI());
            return false;
        }
        return true;
    }

    private static boolean isJsonContentType(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            return false;
        }
        try {
            MediaType parsed = MediaType.parseMediaType(contentType);
            return MediaType.APPLICATION_JSON.includes(parsed);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private void writeError(HttpServletResponse response, int status, String error, String message, String path)
            throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        ErrorResponse body = new ErrorResponse(Instant.now(), status, error, message, path);
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
