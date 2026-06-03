package com.aiusage.tracking.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "usage_logs")
public class UsageLogEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "api_key_id", nullable = false)
    private ApiKeyEntity apiKey;

    @Column(length = 255)
    private String model;

    @Column(length = 128)
    private String operation;

    @Column(name = "prompt_tokens", nullable = false)
    private long promptTokens;

    @Column(name = "completion_tokens", nullable = false)
    private long completionTokens;

    @Column(name = "total_tokens", nullable = false)
    private long totalTokens;

    @Column(name = "external_request_id", length = 255)
    private String externalRequestId;

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected UsageLogEntity() {}

    public UsageLogEntity(
            UUID id,
            ApplicationEntity application,
            ApiKeyEntity apiKey,
            String model,
            String operation,
            long promptTokens,
            long completionTokens,
            long totalTokens,
            String externalRequestId,
            String metadataJson,
            Instant recordedAt,
            Instant createdAt) {
        this.id = id;
        this.application = application;
        this.apiKey = apiKey;
        this.model = model;
        this.operation = operation;
        this.promptTokens = promptTokens;
        this.completionTokens = completionTokens;
        this.totalTokens = totalTokens;
        this.externalRequestId = externalRequestId;
        this.metadataJson = metadataJson;
        this.recordedAt = recordedAt;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public ApplicationEntity getApplication() {
        return application;
    }

    public ApiKeyEntity getApiKey() {
        return apiKey;
    }

    public String getModel() {
        return model;
    }

    public String getOperation() {
        return operation;
    }

    public long getPromptTokens() {
        return promptTokens;
    }

    public long getCompletionTokens() {
        return completionTokens;
    }

    public long getTotalTokens() {
        return totalTokens;
    }

    public String getExternalRequestId() {
        return externalRequestId;
    }

    public String getMetadataJson() {
        return metadataJson;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
