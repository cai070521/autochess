# 数据字典（D1 初版）

## account
id BIGSERIAL PK；username VARCHAR(64) UNIQUE NOT NULL；password_hash VARCHAR(100) NOT NULL；created_at TIMESTAMPTZ

## player_asset
account_id BIGINT PK/FK；gold BIGINT NOT NULL DEFAULT 0；materials BIGINT NOT NULL DEFAULT 0；version BIGINT NOT NULL DEFAULT 0（乐观锁）；updated_at TIMESTAMPTZ

## inventory
id PK；account_id FK；item_type VARCHAR(32)（HERO/MINION/GEM）；item_id VARCHAR(64)；qty INT；level INT（英雄1～5/小兵1～3，D2 加 CHECK）；star INT；UNIQUE(account_id,item_type,item_id)

## match
id PK；account_id FK；mode VARCHAR(16)（PVE/PVP）；seed BIGINT；config_version VARCHAR(32)；status VARCHAR(16)（CREATED/RUNNING/FINISHED）；created_at

## snapshot
id PK；match_id FK；round INT；payload JSONB；hash VARCHAR(64)；prev_hash VARCHAR(64)；config_version；created_at；UNIQUE(match_id,round)

## validation_log
id PK；match_id；round；result VARCHAR(16)（PASS/FAIL）；reason TEXT；created_at

## pvp_leaderboard
id PK；season VARCHAR(32)；account_id FK；points INT DEFAULT 1000；source VARCHAR(16)（HUMAN/BOT）；updated_at；UNIQUE(season,account_id)

## pve_progress
id PK；account_id FK；layer INT；cleared BOOLEAN；best_round INT；updated_at；UNIQUE(account_id,layer)

## idempotency_record
id PK；idem_key VARCHAR(128)；account_id；endpoint VARCHAR(128)；request_hash VARCHAR(64)；response JSONB；created_at；UNIQUE(idem_key,account_id,endpoint)

枚举：mode∈{PVE,PVP}；status∈{CREATED,RUNNING,FINISHED}；source∈{HUMAN,BOT}；item_type∈{HERO,MINION,GEM}；validation result∈{PASS,FAIL}