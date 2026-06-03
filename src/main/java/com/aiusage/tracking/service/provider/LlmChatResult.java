package com.aiusage.tracking.service.provider;

public record LlmChatResult(String completionText, long promptTokens, long completionTokens, String externalRequestId) {}
