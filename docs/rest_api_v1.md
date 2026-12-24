# REST API 清单 v1（D1 冻结）

统一响应 envelope：
{ "ok": true, "code": "OK", "message": "success", "data": {...}, "requestId": "..." }

统一错误 envelope：
{ "ok": false, "code": "AUTH_401", "message": "...", "data": null, "requestId": "..." }

幂等头约定：`Idempotency-Key: <client-uuid>`（D2 起用于写接口）

| 方法 | 路径 | 鉴权 | 说明 |
|---|---|---|---|
| GET | /health | 否 | 健康检查，返回 configVersion |
| POST | /api/v1/dev/register | 否 | 开发注册（仅开发环境） |
| POST | /api/v1/auth/login | 否 | 登录，返回 JWT |
| GET | /api/v1/assets/me | Bearer | 读取当前账号资产 |
| POST | /api/v1/matches | Bearer | 创建对局（D3 实现，先冻结命名） |
| POST | /api/v1/matches/{id}/snapshots | Bearer | 上传快照（D4 实现） |
| POST | /api/v1/pve/attempts | Bearer | PVE 尝试（D5 实现） |
| GET | /api/v1/pvp/leaderboard | Bearer | 排行榜（D6 实现） |

DTO 命名冻结：LoginReq/LoginResp、AssetResp、MatchCreateReq、SnapshotUploadReq、PveAttemptReq、LeaderboardResp。
configVersion：`v0.0.4-D1`。