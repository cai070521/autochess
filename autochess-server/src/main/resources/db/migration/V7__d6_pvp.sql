-- D6：PVP 积分/排行/日志索引与约束

-- pvp_leaderboard 已有 season/account_id 唯一、points、source
ALTER TABLE pvp_leaderboard
    ADD CONSTRAINT chk_pvp_points_nonneg CHECK (points >= 0),
    ADD CONSTRAINT chk_pvp_source CHECK (source IN ('HUMAN','BOT'));

-- 排行榜按积分排序索引
CREATE INDEX IF NOT EXISTS idx_leaderboard_season_points
    ON pvp_leaderboard(season, points DESC, updated_at DESC);

-- 校验日志按 match/round/created 查询
CREATE INDEX IF NOT EXISTS idx_validation_match_round_created
    ON validation_log(match_id, round, created_at DESC);

-- PVP 积分流水审计表
CREATE TABLE IF NOT EXISTS pvp_points_log (
                                              id             BIGSERIAL PRIMARY KEY,
                                              account_id     BIGINT NOT NULL REFERENCES account(id),
    match_id       BIGINT,
    season         VARCHAR(32) NOT NULL,
    delta          INT NOT NULL,
    points_after   INT NOT NULL,
    source         VARCHAR(16) NOT NULL,
    config_version VARCHAR(32) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_pvp_log_source CHECK (source IN ('HUMAN','BOT')),
    CONSTRAINT chk_pvp_log_points_after_nonneg CHECK (points_after >= 0)
    );

CREATE INDEX IF NOT EXISTS idx_pvp_log_account_created
    ON pvp_points_log(account_id, created_at DESC);