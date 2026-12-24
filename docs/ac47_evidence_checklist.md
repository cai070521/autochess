# AC-47 证据清单（D1 建立，D2～D9 逐项留证）

- [ √] 空库迁移版本可查：`SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;`
- 已通过，见截图![img.png](img.png)
- [ √] 空库初始化脚本可重复执行：Flyway 二次启动无报错
- [ √] 非法负值/越界被 DB 拒绝（D2 加 CHECK 后补证据）![img_1.png](img_1.png)
- [√ ] `player_asset.version` 乐观锁有效（D2 并发 409 证据）![img_2.png](img_2.png)
- [ ] 迁移可重放：干净库重跑 V1/V2 成功
- [√ ] 未带 Token 401 + 统一 envelope（D1 可留证）
- [ √] 错误统一 envelope（D1 可留证）
- [ ] 日志脱敏、无 Token/密码（D7～D8 复核）