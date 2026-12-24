package com.autochess.server.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@Service
public class SnapshotService {

    private final JdbcTemplate jdbc;

    public SnapshotService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record UploadResult(long snapshotId, boolean accepted, String reason, String hash, String prevHash) {}

    /**
     * 最小竖切版：校验 hash/prev_hash 链 + 写 validation_log + 接受快照。
     * 后续 B 提供共享内核复算接口后，把 recomputeCheck 替换为真实复算。
     */
    @Transactional
    public UploadResult upload(long accountId, long matchId, int round,
                               String payload, String hash, String prevHash, String requestId) {
        // 1. 校验对局归属
        var matches = jdbc.queryForList(
                "SELECT id, config_version FROM match WHERE id = ? AND account_id = ?",
                matchId, accountId);
        if (matches.isEmpty()) {
            throw new IllegalArgumentException("对局不存在或无权访问");
        }
        String configVersion = String.valueOf(matches.get(0).get("config_version"));

        // 2. 规范化 JSON + hash 校验（最小版：hash 必须等于 payload 的 SHA-256 摘要）
        String normalized = normalizePayload(payload);
        String expectedHash = sha256Hex(normalized);
        boolean hashOk = expectedHash.equals(hash);

        // 3. prev_hash 链校验：本轮 round>1 时，prevHash 必须等于上一轮快照 hash
        boolean prevOk = true;
        if (round > 1) {
            var prev = jdbc.queryForList(
                    "SELECT hash FROM snapshot WHERE match_id = ? AND round = ?", matchId, round - 1);
            if (prev.isEmpty() || !String.valueOf(prev.get(0).get("hash")).equals(prevHash)) {
                prevOk = false;
            }
        }

        if (!hashOk || !prevOk) {
            String reason = !hashOk ? "HASH_MISMATCH" : "PREV_HASH_MISMATCH";
            jdbc.update(
                    "INSERT INTO validation_log(match_id, round, result, reason, snapshot_id, config_version, request_id) " +
                            "VALUES (?, ?, 'FAIL', ?, NULL, ?, ?)",
                    matchId, round, reason, configVersion, requestId);
            return new UploadResult(-1, false, reason, hash, prevHash);
        }

        // 4. 写接受快照 + 验证日志（同事务）
        long snapshotId;
        try {
            snapshotId = jdbc.queryForObject(
                    "INSERT INTO snapshot(match_id, round, payload, hash, prev_hash, config_version) " +
                            "VALUES (?, ?, ?::jsonb, ?, ?, ?) RETURNING id",
                    Long.class, matchId, round, normalized, hash, prevHash, configVersion);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            return new UploadResult(-1, false, "DUPLICATE_SNAPSHOT", hash, prevHash);
        }

        jdbc.update(
                "INSERT INTO validation_log(match_id, round, result, reason, snapshot_id, config_version, request_id) " +
                        "VALUES (?, ?, 'PASS', NULL, ?, ?, ?)",
                matchId, round, snapshotId, configVersion, requestId);

        return new UploadResult(snapshotId, true, "ACCEPTED", hash, prevHash);
    }

    private String normalizePayload(String payload) {
        // D4 最小版：去首尾空白，保留原 JSON 文本作为规范化输入
        return payload == null ? "{}" : payload.trim();
    }

    private String sha256Hex(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}