# 日志保留策略（D6）

- validation_log / 审计日志保留 30 天
- 清理 SQL：DELETE FROM validation_log WHERE created_at < now() - interval '30 days';
- 校验 SQL：SELECT count(*) AS old_logs FROM validation_log WHERE created_at < now() - interval '30 days';
- 执行方式：D7/D8 定时任务或运维脚本