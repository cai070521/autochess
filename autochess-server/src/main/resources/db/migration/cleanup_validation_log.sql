-- D6：验证日志 30 天保留策略（由 D7/D8 或定时任务执行）
DELETE FROM validation_log
WHERE created_at < now() - interval '30 days';