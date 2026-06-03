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
@Table(name = "billing_invoices")
public class BillingInvoiceEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;

    @Column(name = "period_start", nullable = false)
    private Instant periodStart;

    @Column(name = "period_end", nullable = false)
    private Instant periodEnd;

    @Column(name = "tokens_billed", nullable = false)
    private long tokensBilled;

    @Column(name = "amount_cents", nullable = false)
    private int amountCents;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "line_items_json")
    private String lineItemsJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected BillingInvoiceEntity() {}

    public BillingInvoiceEntity(
            UUID id,
            ApplicationEntity application,
            Instant periodStart,
            Instant periodEnd,
            long tokensBilled,
            int amountCents,
            String currency,
            String status,
            String lineItemsJson,
            Instant createdAt) {
        this.id = id;
        this.application = application;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.tokensBilled = tokensBilled;
        this.amountCents = amountCents;
        this.currency = currency;
        this.status = status;
        this.lineItemsJson = lineItemsJson;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public ApplicationEntity getApplication() {
        return application;
    }

    public long getTokensBilled() {
        return tokensBilled;
    }

    public int getAmountCents() {
        return amountCents;
    }

    public String getStatus() {
        return status;
    }
}
