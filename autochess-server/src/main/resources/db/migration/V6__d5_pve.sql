-- D5：PVE 表与约束

CREATE TABLE IF NOT EXISTS pve_daily_attempt (
                                                 id          BIGSERIAL PRIMARY KEY,
                                                 account_id  BIGINT NOT NULL REFERENCES account(id),
    pve_day     DATE NOT NULL,
    used_count  INT NOT NULL DEFAULT 0,
    max_count   INT NOT NULL DEFAULT 5,
    version     BIGINT NOT NULL DEFAULT 0,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (account_id, pve_day),
    CONSTRAINT chk_pve_daily_used_nonneg CHECK (used_count >= 0),
    CONSTRAINT chk_pve_daily_max CHECK (max_count >= 0),
    CONSTRAINT chk_pve_daily_used_le_max CHECK (used_count <= max_count)
    );

CREATE TABLE IF NOT EXISTS pve_attempt (
                                           id             BIGSERIAL PRIMARY KEY,
                                           account_id     BIGINT NOT NULL REFERENCES account(id),
    layer          INT NOT NULL,
    result         VARCHAR(16) NOT NULL,
    round_reached  INT NOT NULL DEFAULT 0,
    reward_gold    BIGINT NOT NULL DEFAULT 0,
    reward_materials BIGINT NOT NULL DEFAULT 0,
    config_version VARCHAR(32) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_pve_attempt_layer CHECK (layer BETWEEN 1 AND 5),
    CONSTRAINT chk_pve_attempt_result CHECK (result IN ('WIN','LOSE','SWEEP')),
    CONSTRAINT chk_pve_attempt_round CHECK (round_reached >= 0),
    CONSTRAINT chk_pve_attempt_reward_nonneg CHECK (reward_gold >= 0 AND reward_materials >= 0)
    );

CREATE TABLE IF NOT EXISTS pve_reward_log (
                                              id             BIGSERIAL PRIMARY KEY,
                                              account_id     BIGINT NOT NULL REFERENCES account(id),
    attempt_id     BIGINT REFERENCES pve_attempt(id),
    reward_type    VARCHAR(32) NOT NULL,
    amount         BIGINT NOT NULL,
    config_version VARCHAR(32) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_pve_reward_type CHECK (reward_type IN ('GOLD','MATERIAL','SHARD','GEM_SHARD')),
    CONSTRAINT chk_pve_reward_amount_nonneg CHECK (amount >= 0)
    );

-- pve_progress 已有 account_id/layer 唯一，补约束
ALTER TABLE pve_progress
    ADD CONSTRAINT chk_pve_progress_layer CHECK (layer BETWEEN 1 AND 5),
    ADD CONSTRAINT chk_pve_progress_best_round CHECK (best_round >= 0);

-- 常用索引
CREATE INDEX IF NOT EXISTS idx_pve_attempt_account ON pve_attempt(account_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_pve_reward_account ON pve_reward_log(account_id, created_at DESC);