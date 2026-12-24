package com.autochess.server.idempotency;

import tools.jackson.databind.json.JsonMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class IdempotencyService {

    private final JdbcTemplate jdbc;
    private final JsonMapper jsonMapper;

    public IdempotencyService(JdbcTemplate jdbc, JsonMapper jsonMapper) {
        this.jdbc = jdbc;
        this.jsonMapper = jsonMapper;
    }

    public record Record(String idemKey, long accountId, String endpoint, String requestHash, String responseJson) {}

    public Record find(String idemKey, long accountId, String endpoint) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT idem_key, account_id, endpoint, request_hash, response::text AS response_json " +
                        "FROM idempotency_record WHERE idem_key = ? AND account_id = ? AND endpoint = ?",
                idemKey, accountId, endpoint);
        if (rows.isEmpty()) return null;
        Map<String, Object> r = rows.get(0);
        return new Record(
                (String) r.get("idem_key"),
                ((Number) r.get("account_id")).longValue(),
                (String) r.get("endpoint"),
                (String) r.get("request_hash"),
                (String) r.get("response_json"));
    }

    public void save(String idemKey, long accountId, String endpoint, String requestHash, String responseBody) {
        jdbc.update(
                "INSERT INTO idempotency_record(idem_key, account_id, endpoint, request_hash, response) " +
                        "VALUES (?, ?, ?, ?, ?::jsonb) ON CONFLICT (idem_key, account_id, endpoint) DO NOTHING",
                idemKey, accountId, endpoint, requestHash, responseBody);
    }
}