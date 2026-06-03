CREATE TABLE applications (
    id              UUID PRIMARY KEY,
    name            VARCHAR(255) NOT NULL,
    description     VARCHAR(2000),
    monthly_token_quota BIGINT NOT NULL DEFAULT 0,
    tokens_consumed_in_period BIGINT NOT NULL DEFAULT 0,
    period_start    TIMESTAMP WITH TIME ZONE NOT NULL,
    period_end      TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE api_keys (
    id              UUID PRIMARY KEY,
    application_id  UUID NOT NULL REFERENCES applications (id) ON DELETE CASCADE,
    key_hash        VARCHAR(128) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    last_used_at    TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_api_keys_hash UNIQUE (key_hash)
);

CREATE INDEX idx_api_keys_application ON api_keys (application_id);

CREATE TABLE usage_logs (
    id              UUID PRIMARY KEY,
    application_id  UUID NOT NULL REFERENCES applications (id) ON DELETE CASCADE,
    api_key_id      UUID NOT NULL REFERENCES api_keys (id) ON DELETE CASCADE,
    model           VARCHAR(255),
    operation       VARCHAR(128),
    prompt_tokens   BIGINT NOT NULL DEFAULT 0,
    completion_tokens BIGINT NOT NULL DEFAULT 0,
    total_tokens    BIGINT NOT NULL DEFAULT 0,
    external_request_id VARCHAR(255),
    metadata_json   TEXT,
    recorded_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_usage_logs_application_recorded ON usage_logs (application_id, recorded_at DESC);
CREATE INDEX idx_usage_logs_api_key_recorded ON usage_logs (api_key_id, recorded_at DESC);
