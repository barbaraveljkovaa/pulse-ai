package com.aiusage.tracking.security;

import java.util.UUID;

public record AdminPrincipal(UUID adminId, String email) {}
