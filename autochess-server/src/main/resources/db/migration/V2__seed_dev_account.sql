-- 开发账号：dev / 123456
-- 下面 hash 由 BCrypt 生成，若需替换可调用 /api/v1/dev/register 重新建号
INSERT INTO account(username, password_hash)
VALUES ('dev', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy')
    ON CONFLICT (username) DO NOTHING;

INSERT INTO player_asset(account_id, gold, materials, version)
SELECT id, 1000, 100, 0 FROM account WHERE username = 'dev'
    ON CONFLICT (account_id) DO NOTHING;