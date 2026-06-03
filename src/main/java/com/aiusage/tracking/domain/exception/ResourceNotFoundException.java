package com.aiusage.tracking.domain.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException application(UUID id) {
        return new ResourceNotFoundException("Application not found: " + id);
    }

    public static ResourceNotFoundException apiKey(UUID id) {
        return new ResourceNotFoundException("API key not found: " + id);
    }
}
