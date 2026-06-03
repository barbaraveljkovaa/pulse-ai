package com.aiusage.tracking.service;

import java.time.Duration;
import java.util.UUID;

public interface TokenRateLimiter {

    void enforce(UUID applicationId, long additionalTokens, long maxTokensPerWindow, Duration window);
}
