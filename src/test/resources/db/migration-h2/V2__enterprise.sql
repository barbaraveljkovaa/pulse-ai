CREATE TABLE admin_users (
    id              UUID PRIMARY KEY,
    email           VARCHAR(255) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_admin_users_email UNIQUE (email)
);

CREATE TABLE subscription_plans (
    id                              UUID PRIMARY KEY,
    code                            VARCHAR(64) NOT NULL,
    name                            VARCHAR(255) NOT NULL,
    description                     VARCHAR(2000),
    monthly_token_quota             BIGINT NOT NULL,
    base_price_cents                INTEGER NOT NULL DEFAULT 0,
    overage_cents_per_million_tokens INTEGER NOT NULL DEFAULT 0,
    active                          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at                      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_subscription_plans_code UNIQUE (code)
);

CREATE TABLE billing_invoices (
    id              UUID PRIMARY KEY,
    application_id  UUID NOT NULL REFERENCES applications (id) ON DELETE CASCADE,
    period_start    TIMESTAMP WITH TIME ZONE NOT NULL,
    period_end      TIMESTAMP WITH TIME ZONE NOT NULL,
    tokens_billed   BIGINT NOT NULL,
    amount_cents    INTEGER NOT NULL,
    currency        VARCHAR(3) NOT NULL DEFAULT 'USD',
    status          VARCHAR(32) NOT NULL,
    line_items_json TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_billing_invoices_application ON billing_invoices (application_id, created_at DESC);

ALTER TABLE applications
    ADD COLUMN subscription_plan_id UUID REFERENCES subscription_plans (id);

INSERT INTO subscription_plans (id, code, name, description, monthly_token_quota, base_price_cents, overage_cents_per_million_tokens, active, created_at)
VALUES
    ('00000000-0000-0000-0000-000000000001', 'FREE', 'Free', 'Starter tier for evaluation', 100000, 0, 0, TRUE, CURRENT_TIMESTAMP),
    ('00000000-0000-0000-0000-000000000002', 'STARTER', 'Starter', 'Small teams and prototypes', 1000000, 2900, 500, TRUE, CURRENT_TIMESTAMP),
    ('00000000-0000-0000-0000-000000000003', 'PRO', 'Pro', 'Production workloads', 10000000, 9900, 350, TRUE, CURRENT_TIMESTAMP),
    ('00000000-0000-0000-0000-000000000004', 'ENTERPRISE', 'Enterprise', 'Custom scale and support', 100000000, 49900, 200, TRUE, CURRENT_TIMESTAMP);
