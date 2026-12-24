CREATE TABLE IF NOT EXISTS account (
                                       id            BIGSERIAL PRIMARY KEY,
                                       username      VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS player_asset (
                                            account_id BIGINT PRIMARY KEY REFERENCES account(id),
    gold       BIGINT NOT NULL DEFAULT 0,
    materials  BIGINT NOT NULL DEFAULT 0,
    version    BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS inventory (
                                         id         BIGSERIAL PRIMARY KEY,
                                         account_id BIGINT NOT NULL REFERENCES account(id),
    item_type  VARCHAR(32) NOT NULL,
    item_id    VARCHAR(64) NOT NULL,
    qty        INT NOT NULL DEFAULT 0,
    level      INT NOT NULL DEFAULT 1,
    star       INT NOT NULL DEFAULT 1,
    UNIQUE (account_id, item_type, item_id)
    );

CREATE TABLE IF NOT EXISTS match (
                                     id             BIGSERIAL PRIMARY KEY,
                                     account_id     BIGINT NOT NULL REFERENCES account(id),
    mode           VARCHAR(16) NOT NULL,
    seed           BIGINT NOT NULL,
    config_version VARCHAR(32) NOT NULL,
    status         VARCHAR(16) NOT NULL DEFAULT 'CREATED',
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS snapshot (
                                        id             BIGSERIAL PRIMARY KEY,
                                        match_id       BIGINT NOT NULL REFERENCES match(id),
    round          INT NOT NULL,
    payload        JSONB NOT NULL,
    hash           VARCHAR(64) NOT NULL,
    prev_hash      VARCHAR(64),
    config_version VARCHAR(32) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (match_id, round)
    );

CREATE TABLE IF NOT EXISTS validation_log (
                                              id         BIGSERIAL PRIMARY KEY,
                                              match_id   BIGINT NOT NULL,
                                              round      INT NOT NULL,
                                              result     VARCHAR(16) NOT NULL,
    reason     TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS pvp_leaderboard (
                                               id         BIGSERIAL PRIMARY KEY,
                                               season     VARCHAR(32) NOT NULL,
    account_id BIGINT NOT NULL REFERENCES account(id),
    points     INT NOT NULL DEFAULT 1000,
    source     VARCHAR(16) NOT NULL DEFAULT 'HUMAN',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (season, account_id)
    );

CREATE TABLE IF NOT EXISTS pve_progress (
                                            id         BIGSERIAL PRIMARY KEY,
                                            account_id BIGINT NOT NULL REFERENCES account(id),
    layer      INT NOT NULL,
    cleared    BOOLEAN NOT NULL DEFAULT FALSE,
    best_round INT NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (account_id, layer)
    );

CREATE TABLE IF NOT EXISTS idempotency_record (
                                                  id           BIGSERIAL PRIMARY KEY,
                                                  idem_key     VARCHAR(128) NOT NULL,
    account_id   BIGINT NOT NULL,
    endpoint     VARCHAR(128) NOT NULL,
    request_hash VARCHAR(64) NOT NULL,
    response     JSONB,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (idem_key, account_id, endpoint)
    );