package com.aiusage.tracking.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "subscription_plans")
public class SubscriptionPlanEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(name = "monthly_token_quota", nullable = false)
    private long monthlyTokenQuota;

    @Column(name = "base_price_cents", nullable = false)
    private int basePriceCents;

    @Column(name = "overage_cents_per_million_tokens", nullable = false)
    private int overageCentsPerMillionTokens;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected SubscriptionPlanEntity() {}

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public long getMonthlyTokenQuota() {
        return monthlyTokenQuota;
    }

    public int getBasePriceCents() {
        return basePriceCents;
    }

    public int getOverageCentsPerMillionTokens() {
        return overageCentsPerMillionTokens;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
