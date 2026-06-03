package com.aiusage.tracking.security;

import java.util.UUID;

public record ApiClientPrincipal(UUID applicationId, UUID apiKeyId) {}
