# ERD（D1 初版）

account 1──1 player_asset
account 1──N inventory
account 1──N match 1──N snapshot
match 1──N validation_log
account 1──N pvp_leaderboard（season 维度唯一）
account 1──N pve_progress（layer 维度唯一）
idempotency_record：按 (idem_key, account_id, endpoint) 唯一

主键：各表 id / account_id
外键：player_asset.account_id→account.id；inventory.account_id→account.id；match.account_id→account.id；snapshot.match_id→match.id；pvp_leaderboard.account_id→account.id；pve_progress.account_id→account.id
唯一键：account.username；inventory(account_id,item_type,item_id)；snapshot(match_id,round)；pvp_leaderboard(season,account_id)；pve_progress(account_id,layer)；idempotency_record(idem_key,account_id,endpoint)
配置版本字段：match.config_version、snapshot.config_version