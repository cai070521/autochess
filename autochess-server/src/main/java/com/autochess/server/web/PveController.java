package com.autochess.server.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class PveController {

    private final JdbcTemplate jdbc;
    private static final String CONFIG_VERSION = "v0.0.4-D1";

    public PveController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record PveAttemptReq(int layer, String result, int roundReached) {}

    @Transactional
    @PostMapping("/pve/attempts")
    public ApiEnvelope<Map<String, Object>> attempt(
            @RequestBody PveAttemptReq req,
            HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = currentAccountId();
        LocalDate today = LocalDate.now();

        if (req.layer() < 1 || req.layer() > 5) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "layer 必须 1~5");
        }
        if (!"WIN".equals(req.result()) && !"LOSE".equals(req.result())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "result 只能是 WIN/LOSE");
        }

        // 确保当天次数行存在
        jdbc.update(
                "INSERT INTO pve_daily_attempt(account_id, pve_day, used_count, max_count) " +
                        "VALUES (?, ?, 0, 5) ON CONFLICT (account_id, pve_day) DO NOTHING",
                accountId, today);

        if ("LOSE".equals(req.result())) {
            // 失败不扣次数，记录 attempt
            long attemptId = jdbc.queryForObject(
                    "INSERT INTO pve_attempt(account_id, layer, result, round_reached, reward_gold, reward_materials, config_version) " +
                            "VALUES (?, ?, 'LOSE', ?, 0, 0, ?) RETURNING id",
                    Long.class, accountId, req.layer(), req.roundReached(), CONFIG_VERSION);
            return ApiEnvelope.ok(Map.of(
                    "attemptId", attemptId,
                    "result", "LOSE",
                    "deducted", false
            ), rid);
        }

        // WIN：扣次数（并发保护：used_count < max_count）
        int updated = jdbc.update(
                "UPDATE pve_daily_attempt SET used_count = used_count + 1, version = version + 1, updated_at = now() " +
                        "WHERE account_id = ? AND pve_day = ? AND used_count < max_count",
                accountId, today);
        if (updated == 0) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "今日 PVE 次数已用完");
        }

        // 首通判定 + 奖励（最小版：首次通关某层给 gold=100；否则给 20）
        var progress = jdbc.queryForList(
                "SELECT cleared FROM pve_progress WHERE account_id = ? AND layer = ?",
                accountId, req.layer());
        boolean firstClear = progress.isEmpty() || !Boolean.TRUE.equals(progress.get(0).get("cleared"));
        long rewardGold = firstClear ? 100 : 20;
        long rewardMaterials = firstClear ? 10 : 2;

        if (firstClear) {
            jdbc.update(
                    "INSERT INTO pve_progress(account_id, layer, cleared, best_round, updated_at) " +
                            "VALUES (?, ?, TRUE, ?, now()) " +
                            "ON CONFLICT (account_id, layer) DO UPDATE SET cleared = TRUE, best_round = GREATEST(pve_progress.best_round, EXCLUDED.best_round), updated_at = now()",
                    accountId, req.layer(), req.roundReached());
        } else {
            jdbc.update(
                    "UPDATE pve_progress SET best_round = GREATEST(best_round, ?), updated_at = now() " +
                            "WHERE account_id = ? AND layer = ?",
                    req.roundReached(), accountId, req.layer());
        }

        // 发奖：乐观锁更新资产
        int assetUpdated = jdbc.update(
                "UPDATE player_asset SET gold = gold + ?, materials = materials + ?, version = version + 1, updated_at = now() " +
                        "WHERE account_id = ?",
                rewardGold, rewardMaterials, accountId);
        if (assetUpdated == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "资产不存在");
        }

        long attemptId = jdbc.queryForObject(
                "INSERT INTO pve_attempt(account_id, layer, result, round_reached, reward_gold, reward_materials, config_version) " +
                        "VALUES (?, ?, 'WIN', ?, ?, ?, ?) RETURNING id",
                Long.class, accountId, req.layer(), req.roundReached(), rewardGold, rewardMaterials, CONFIG_VERSION);

        jdbc.update(
                "INSERT INTO pve_reward_log(account_id, attempt_id, reward_type, amount, config_version) VALUES (?, ?, 'GOLD', ?, ?)",
                accountId, attemptId, rewardGold, CONFIG_VERSION);
        jdbc.update(
                "INSERT INTO pve_reward_log(account_id, attempt_id, reward_type, amount, config_version) VALUES (?, ?, 'MATERIAL', ?, ?)",
                accountId, attemptId, rewardMaterials, CONFIG_VERSION);

        var asset = jdbc.queryForList(
                "SELECT account_id, gold, materials, version FROM player_asset WHERE account_id = ?", accountId);

        return ApiEnvelope.ok(Map.of(
                "attemptId", attemptId,
                "result", "WIN",
                "firstClear", firstClear,
                "rewardGold", rewardGold,
                "rewardMaterials", rewardMaterials,
                "deducted", true,
                "asset", asset.get(0)
        ), rid);
    }

    private long currentAccountId() {
        return Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getName());
    }
    @Transactional
    @PostMapping("/pve/sweep")
    public ApiEnvelope<Map<String, Object>> sweep(
            @RequestBody Map<String, Object> body,
            HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = currentAccountId();
        LocalDate today = LocalDate.now();
        int layer = ((Number) body.get("layer")).intValue();

        if (layer < 1 || layer > 5) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "layer 必须 1~5");
        }

        // 必须已通关该层才能扫荡
        var progress = jdbc.queryForList(
                "SELECT cleared FROM pve_progress WHERE account_id = ? AND layer = ?",
                accountId, layer);
        if (progress.isEmpty() || !Boolean.TRUE.equals(progress.get(0).get("cleared"))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "该层未通关，不能扫荡");
        }

        jdbc.update(
                "INSERT INTO pve_daily_attempt(account_id, pve_day, used_count, max_count) " +
                        "VALUES (?, ?, 0, 5) ON CONFLICT (account_id, pve_day) DO NOTHING",
                accountId, today);

        int updated = jdbc.update(
                "UPDATE pve_daily_attempt SET used_count = used_count + 1, version = version + 1, updated_at = now() " +
                        "WHERE account_id = ? AND pve_day = ? AND used_count < max_count",
                accountId, today);
        if (updated == 0) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "今日 PVE 次数已用完");
        }

        long rewardGold = 20;
        long rewardMaterials = 2;

        jdbc.update(
                "UPDATE player_asset SET gold = gold + ?, materials = materials + ?, version = version + 1, updated_at = now() " +
                        "WHERE account_id = ?",
                rewardGold, rewardMaterials, accountId);

        long attemptId = jdbc.queryForObject(
                "INSERT INTO pve_attempt(account_id, layer, result, round_reached, reward_gold, reward_materials, config_version) " +
                        "VALUES (?, ?, 'SWEEP', 0, ?, ?, ?) RETURNING id",
                Long.class, accountId, layer, rewardGold, rewardMaterials, CONFIG_VERSION);

        jdbc.update(
                "INSERT INTO pve_reward_log(account_id, attempt_id, reward_type, amount, config_version) VALUES (?, ?, 'GOLD', ?, ?)",
                accountId, attemptId, rewardGold, CONFIG_VERSION);
        jdbc.update(
                "INSERT INTO pve_reward_log(account_id, attempt_id, reward_type, amount, config_version) VALUES (?, ?, 'MATERIAL', ?, ?)",
                accountId, attemptId, rewardMaterials, CONFIG_VERSION);

        var asset = jdbc.queryForList(
                "SELECT account_id, gold, materials, version FROM player_asset WHERE account_id = ?", accountId);

        return ApiEnvelope.ok(Map.of(
                "attemptId", attemptId,
                "result", "SWEEP",
                "layer", layer,
                "rewardGold", rewardGold,
                "rewardMaterials", rewardMaterials,
                "asset", asset.get(0)
        ), rid);
    }
}