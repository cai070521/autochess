package com.autochess.server.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class PvpController {

    private final JdbcTemplate jdbc;
    private static final String SEASON = "S1";
    private static final String CONFIG_VERSION = "v0.0.4-D1";

    public PvpController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record PvpResultReq(long matchId, boolean win, String source) {}

    @Transactional
    @PostMapping("/pvp/result")
    public ApiEnvelope<Map<String, Object>> result(
            @RequestBody PvpResultReq req,
            HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = currentAccountId();
        String source = req.source() == null ? "HUMAN" : req.source();
        if (!"HUMAN".equals(source) && !"BOT".equals(source)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "source 只能是 HUMAN/BOT");
        }

        // 校验对局存在且属于当前账号；校验日志若该 match/round 有 FAIL，则不计分
        var matches = jdbc.queryForList(
                "SELECT id, mode, config_version FROM match WHERE id = ? AND account_id = ?",
                req.matchId(), accountId);
        if (matches.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "对局不存在或无权访问");
        }

        var failCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM validation_log WHERE match_id = ? AND result = 'FAIL'",
                Integer.class, req.matchId());
        if (failCount != null && failCount > 0) {
            jdbc.update(
                    "INSERT INTO validation_log(match_id, round, result, reason, config_version, request_id) " +
                            "VALUES (?, 0, 'FAIL', 'PVP_NOT_SCORED', ?, ?)",
                    req.matchId(), CONFIG_VERSION, rid);
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "快照校验失败，不计分不结算");
        }

        // 确保排行榜行存在
        jdbc.update(
                "INSERT INTO pvp_leaderboard(season, account_id, points, source) " +
                        "VALUES (?, ?, 1000, ?) ON CONFLICT (season, account_id) DO NOTHING",
                SEASON, accountId, source);

        int delta;
        if (req.win()) {
            delta = 25;
        } else {
            delta = -15;
        }
        // 人机来源权重 0.5 仅作用本局积分（简化：BOT 时 win +12 / lose -7）
        if ("BOT".equals(source)) {
            delta = req.win() ? 12 : -7;
        }

        // 乐观锁更新积分（points + delta 不能小于 0）
        int updated = jdbc.update(
                "UPDATE pvp_leaderboard SET points = GREATEST(points + ?, 0), source = ?, updated_at = now() " +
                        "WHERE season = ? AND account_id = ?",
                delta, source, SEASON, accountId);
        if (updated == 0) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "积分更新失败");
        }

        var row = jdbc.queryForList(
                "SELECT season, account_id, points, source FROM pvp_leaderboard WHERE season = ? AND account_id = ?",
                SEASON, accountId).get(0);

        jdbc.update(
                "INSERT INTO pvp_points_log(account_id, match_id, season, delta, points_after, source, config_version) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                accountId, req.matchId(), SEASON, delta, row.get("points"), source, CONFIG_VERSION);

        return ApiEnvelope.ok(Map.of(
                "accountId", accountId,
                "season", SEASON,
                "delta", delta,
                "points", row.get("points"),
                "source", source
        ), rid);
    }

    @GetMapping("/pvp/leaderboard")
    public ApiEnvelope<List<Map<String, Object>>> leaderboard(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0") int offset,
            HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        int safeOffset = Math.max(offset, 0);
        var rows = jdbc.queryForList(
                "SELECT season, account_id, points, source, updated_at " +
                        "FROM pvp_leaderboard WHERE season = ? " +
                        "ORDER BY points DESC, updated_at ASC LIMIT ? OFFSET ?",
                SEASON, safeLimit, safeOffset);
        return ApiEnvelope.ok(rows, rid);
    }

    private long currentAccountId() {
        return Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getName());
    }
}