-- D2：基础 CHECK 约束（AC-47 证据）

-- 余额/材料 >= 0
ALTER TABLE player_asset
    ADD CONSTRAINT chk_player_asset_gold_nonneg CHECK (gold >= 0),
    ADD CONSTRAINT chk_player_asset_materials_nonneg CHECK (materials >= 0);

-- inventory：英雄 Lv1~5、小兵 Lv1~3、宝石 G1~G7 / 阶1~3
ALTER TABLE inventory
    ADD CONSTRAINT chk_inventory_qty_nonneg CHECK (qty >= 0),
    ADD CONSTRAINT chk_inventory_level_hero CHECK (item_type <> 'HERO' OR level BETWEEN 1 AND 5),
    ADD CONSTRAINT chk_inventory_level_minion CHECK (item_type <> 'MINION' OR level BETWEEN 1 AND 3),
    ADD CONSTRAINT chk_inventory_gem_grade CHECK (item_type <> 'GEM' OR level BETWEEN 1 AND 7),
    ADD CONSTRAINT chk_inventory_gem_star CHECK (item_type <> 'GEM' OR star BETWEEN 1 AND 3);

-- 常用查询索引
CREATE INDEX IF NOT EXISTS idx_inventory_account ON inventory(account_id);
CREATE INDEX IF NOT EXISTS idx_match_account ON match(account_id);
CREATE INDEX IF NOT EXISTS idx_validation_match ON validation_log(match_id, round);
CREATE INDEX IF NOT EXISTS idx_leaderboard_season_points ON pvp_leaderboard(season, points DESC);