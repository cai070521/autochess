# D9 冻结清单（C）

## 已冻结内容
- API 契约：/health、/api/v1/auth/login、/api/v1/assets/me、/api/v1/matches、/api/v1/matches/{id}/prepare-command、/api/v1/matches/{id}/snapshots、/api/v1/pve/attempts、/api/v1/pve/sweep、/api/v1/pvp/result、/api/v1/pvp/leaderboard
- 数据库迁移：V1~V7，Flyway 当前版本 v7
- configVersion：v0.0.4-D1
- 统一 envelope 与错误码：AUTH_401 / REQ_400 / CONFLICT_409 / NOT_FOUND_404 / SERVER_500

## 证据文件
- docs/ERD.md
- docs/data_dictionary.md
- docs/rest_api_v1.md
- docs/ac47_evidence_checklist.md
- docs/log_retention_policy.md
- docs/d8_loadtest_report.md
- docs/d9_final_backup_restore.md

## 冻结后规则
- 不再加新功能
- 只修 P0 阻塞/严重缺陷
- 配置/实现变更需记 configVersion 并回归
- [√] D9 最终备份：autochess_final_backup.dump
- [√] D9 恢复到 autochess_final_restore，账号/资产/快照/排行/PVE 一致
- [√] D9 冻结清单与证据文件齐备