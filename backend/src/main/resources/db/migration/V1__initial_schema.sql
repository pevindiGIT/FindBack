-- FindBack V2 initial schema

CREATE SEQUENCE item_code_seq START 1;
CREATE SEQUENCE claim_code_seq START 1;

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    full_name     VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER',
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'))
);

CREATE TABLE items (
    id          BIGSERIAL PRIMARY KEY,
    public_code VARCHAR(20)  NOT NULL UNIQUE
        DEFAULT ('FB' || lpad(nextval('item_code_seq')::text, 3, '0')),
    type        VARCHAR(10)  NOT NULL,
    name        VARCHAR(150) NOT NULL,
    category    VARCHAR(100) NOT NULL,
    location    VARCHAR(200) NOT NULL,
    event_date  DATE         NOT NULL,
    description TEXT         NOT NULL,
    contact     VARCHAR(255) NOT NULL,   -- private: never returned by public APIs
    status      VARCHAR(20)  NOT NULL,
    reported_by BIGINT       NOT NULL REFERENCES users (id),
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_items_type CHECK (type IN ('LOST', 'FOUND')),
    CONSTRAINT chk_items_status CHECK (status IN
        ('LOST', 'FOUND', 'CLAIM_PENDING', 'APPROVED', 'RETURNED', 'CLOSED'))
);

CREATE INDEX idx_items_status ON items (status);
CREATE INDEX idx_items_type_status ON items (type, status);

CREATE TABLE claims (
    id               BIGSERIAL PRIMARY KEY,
    public_code      VARCHAR(20)  NOT NULL UNIQUE
        DEFAULT ('CL' || lpad(nextval('claim_code_seq')::text, 3, '0')),
    item_id          BIGINT       NOT NULL REFERENCES items (id),
    claimant_id      BIGINT       NOT NULL REFERENCES users (id),
    claimant_name    VARCHAR(150) NOT NULL,
    claimant_contact VARCHAR(255) NOT NULL,
    proof_description TEXT        NOT NULL,
    claim_date       DATE         NOT NULL DEFAULT CURRENT_DATE,
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    rejection_reason TEXT,
    reviewed_by      BIGINT       REFERENCES users (id),
    reviewed_at      TIMESTAMPTZ,
    version          BIGINT       NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_claims_status CHECK (status IN
        ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT chk_claims_reason CHECK
        (status <> 'REJECTED' OR rejection_reason IS NOT NULL)
);

CREATE INDEX idx_claims_item ON claims (item_id);
CREATE INDEX idx_claims_status ON claims (status);

-- Duplicate prevention: at most one PENDING claim per item.
CREATE UNIQUE INDEX uq_claims_one_pending_per_item
    ON claims (item_id) WHERE status = 'PENDING';
