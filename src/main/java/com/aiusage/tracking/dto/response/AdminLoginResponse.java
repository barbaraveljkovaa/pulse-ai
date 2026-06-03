package com.aiusage.tracking.dto.response;

import java.time.Instant;

public record AdminLoginResponse(String accessToken, String tokenType, Instant expiresAt, String email) {}
