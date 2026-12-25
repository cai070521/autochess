# D9 最终备份恢复记录

- 备份文件：D:\soft\autochess_final_backup.dump
- 源库：autochess（PostgreSQL 19）
- 恢复目标：autochess_final_restore
- Flyway 版本：v7（configVersion v0.0.4-D1）
- 核对结果：
    - account: dev
    - player_asset: gold=1206, materials=121, version=10
    - snapshot count=4
    - pvp_leaderboard: S1 account_id=3 points=1062
    - pve_daily_attempt: account_id=3, pve_day=2026-12-25, used_count=5
    - pve_attempt count=7
    - pvp_points_log count=3
- 结论：恢复后关键数据与源库一致 ✅