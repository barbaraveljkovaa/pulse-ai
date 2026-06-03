package com.aiusage.tracking.dto.response;

import java.util.UUID;

public record CreateApiKeyResponse(UUID id, String name, String plainApiKey, String message) {}
