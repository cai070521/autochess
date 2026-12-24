# AC-47 证据清单（D1 建立，D2～D9 逐项留证）

- [ √] 空库迁移版本可查：`SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;`
- 已通过，见截图![img.png](img.png)
- [ √] 空库初始化脚本可重复执行：Flyway 二次启动无报错
- [ √] 非法负值/越界被 DB 拒绝（D2 加 CHECK 后补证据）![img_1.png](img_1.png)
- [√ ] `player_asset.version` 乐观锁有效（D2 并发 409 证据）![img_2.png](img_2.png)
- [ √] 迁移可重放：干净库重跑 V1/V2 成功
- [√ ] 未带 Token 401 + 统一 envelope（D1 可留证）
- [ √] 错误统一 envelope（D1 可留证）
- [√ ] 日志脱敏、无 Token/密码（D7～D8 复核）
- - [√] 对局创建返回 matchId/seed/configVersion（200 证据）
- [√] 错误 configVersion 被拒（400 REQ_400 证据）
- [√] 准备命令幂等扣费：同 Idempotency-Key 两次不重复扣（gold 1015→1005，version 2→3 证据）
- [√] 重复快照被唯一键拒绝（409 CONFLICT_409 证据）
- [√] 可按 match/round 查快照（200 返回 payload/hash/config_version）
- [√] 快照 round>=1、hash 非空负向约束被 DB 拒绝
- [√] EXPLAIN：snapshot 走 idx_snapshot_match_round；match 走 idx_match_account_created