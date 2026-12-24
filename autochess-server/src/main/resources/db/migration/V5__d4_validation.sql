-- D4：验证日志补充字段与快照事务约束

-- validation_log 增加关联信息
ALTER TABLE validation_log
    ADD COLUMN IF NOT EXISTS snapshot_id BIGINT,
    ADD COLUMN IF NOT EXISTS config_version VARCHAR(32),
    ADD COLUMN IF NOT EXISTS request_id VARCHAR(64);

-- 快照 hash 唯一性兜底（防同 hash 重复）
CREATE UNIQUE INDEX IF NOT EXISTS uk_snapshot_match_round_hash
    ON snapshot(match_id, round, hash);