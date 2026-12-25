# D8 压测初测报告（C）

- 环境：本机 Windows / JDK 27 / PostgreSQL 19 / localhost:8080
- 接口：GET /api/v1/assets/me（带 JWT）
- 样本：100 次
- 结果：avg=25.9ms, p50=25ms, p95=30ms, p99=66ms, 失败=0
- 目标对照：P95 < 300ms ✅；无 5xx/超时
- 说明：本脚本为顺序 100 次初测；真并发压测可在 D8 后补测