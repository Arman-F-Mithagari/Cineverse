
-- =========================================
-- V3: USER AND AUTHENTICATION SCHEMA
-- =========================================

-- 1. Users
CREATE TABLE users (
    user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    password_hash TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'BLOCKED')),
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_users_email
    ON users (LOWER(email));


-- 2. Roles
CREATE TABLE roles (
    role_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO roles (name, description) VALUES
    ('CUSTOMER', 'Browse movies and book tickets'),
    ('ADMIN', 'Manage an assigned theatre chain'),
    ('STAFF', 'Manage assigned theatre operations'),
    ('SUPER_ADMIN', 'Manage the entire Cineverse platform');


-- 3. User roles
CREATE TABLE user_roles (
    user_role_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(user_id),
    role_id UUID NOT NULL REFERENCES roles(role_id),
    chain_id UUID REFERENCES chains(chain_id),
    theatre_id UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CHECK (theatre_id IS NULL OR chain_id IS NOT NULL),

    FOREIGN KEY (theatre_id, chain_id)
        REFERENCES theatres(theatre_id, chain_id),

    UNIQUE NULLS NOT DISTINCT
        (user_id, role_id, chain_id, theatre_id)
);

CREATE INDEX idx_user_roles_user
    ON user_roles(user_id);

CREATE INDEX idx_user_roles_chain
    ON user_roles(chain_id);

CREATE INDEX idx_user_roles_theatre
    ON user_roles(theatre_id);


-- 4. Refresh tokens
CREATE TABLE refresh_tokens (
    refresh_token_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(user_id),
    token_hash TEXT NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    is_revoked BOOLEAN NOT NULL DEFAULT FALSE,
    device_info TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    revoked_at TIMESTAMPTZ,

    CHECK (expires_at > created_at),
    CHECK (
        (is_revoked = FALSE AND revoked_at IS NULL)
        OR
        (is_revoked = TRUE AND revoked_at IS NOT NULL)
    )
);

CREATE INDEX idx_refresh_tokens_user
    ON refresh_tokens(user_id);

CREATE INDEX idx_refresh_tokens_expiry
    ON refresh_tokens(expires_at);
