-- D3：对局/快照域约束与索引

-- match：config_version 非空、mode/status 合法、seed 非空
ALTER TABLE match
    ADD CONSTRAINT chk_match_mode CHECK (mode IN ('PVE','PVP')),
    ADD CONSTRAINT chk_match_status CHECK (status IN ('CREATED','RUNNING','FINISHED'));

-- snapshot：round >= 1，hash 非空，prev_hash 链、唯一键已有
ALTER TABLE snapshot
    ADD CONSTRAINT chk_snapshot_round CHECK (round >= 1),
    ADD CONSTRAINT chk_snapshot_hash_nonempty CHECK (length(hash) > 0);

-- 常用查询索引
CREATE INDEX IF NOT EXISTS idx_match_account_created ON match(account_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_snapshot_match_round ON snapshot(match_id, round);