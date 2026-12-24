package com.autochess.server.web;

import com.autochess.server.service.SnapshotService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SnapshotController {

    private final JdbcTemplate jdbc;
    private final SnapshotService snapshotService;

    public SnapshotController(JdbcTemplate jdbc, SnapshotService snapshotService) {
        this.jdbc = jdbc;
        this.snapshotService = snapshotService;
    }

    public record UploadSnapshotReq(long matchId, int round, String hash, String prevHash, String payload) {}

    @PostMapping("/matches/{matchId}/snapshots")
    public ApiEnvelope<Map<String, Object>> upload(
            @PathVariable long matchId,
            @RequestBody UploadSnapshotReq req,
            HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = Long.parseLong(
                SecurityContextHolder.getContext().getAuthentication().getName());

        if (req.round() < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "round 必须 >= 1");
        }
        if (req.hash() == null || req.hash().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "hash 不能为空");
        }

        try {
            var result = snapshotService.upload(
                    accountId, matchId, req.round(), req.payload(),
                    req.hash(), req.prevHash(), rid);

            if (!result.accepted()) {
                throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT,
                        "快照校验失败: " + result.reason());
            }

            return ApiEnvelope.ok(Map.of(
                    "snapshotId", result.snapshotId(),
                    "matchId", matchId,
                    "round", req.round(),
                    "hash", result.hash()
            ), rid);
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/matches/{matchId}/snapshots/{round}")
    public ApiEnvelope<Map<String, Object>> get(
            @PathVariable long matchId,
            @PathVariable int round,
            HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = Long.parseLong(
                SecurityContextHolder.getContext().getAuthentication().getName());

        var rows = jdbc.queryForList(
                "SELECT s.id, s.match_id, s.round, s.hash, s.prev_hash, s.config_version, s.created_at, s.payload::text AS payload " +
                        "FROM snapshot s JOIN match m ON m.id = s.match_id " +
                        "WHERE s.match_id = ? AND s.round = ? AND m.account_id = ?",
                matchId, round, accountId);
        if (rows.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "快照不存在或无权访问");
        }
        return ApiEnvelope.ok(rows.get(0), rid);
    }
}