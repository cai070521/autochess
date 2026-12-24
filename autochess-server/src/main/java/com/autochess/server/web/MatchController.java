package com.autochess.server.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class MatchController {

    private final JdbcTemplate jdbc;
    private final String serverConfigVersion = "v0.0.4-D1";

    public MatchController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record CreateMatchReq(String mode, long seed, String configVersion) {}
    public record CreateMatchResp(long matchId, long seed, String configVersion, String status) {}

    @PostMapping("/matches")
    public ApiEnvelope<CreateMatchResp> create(@RequestBody CreateMatchReq req, HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = Long.parseLong(
                SecurityContextHolder.getContext().getAuthentication().getName());

        if (req.configVersion() == null || !req.configVersion().equals(serverConfigVersion)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST,
                    "configVersion 不匹配，服务端=" + serverConfigVersion);
        }
        String mode = req.mode() == null ? "PVE" : req.mode();
        if (!"PVE".equals(mode) && !"PVP".equals(mode)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "mode 只能是 PVE/PVP");
        }

        long matchId = jdbc.queryForObject(
                "INSERT INTO match(account_id, mode, seed, config_version, status) " +
                        "VALUES (?, ?, ?, ?, 'CREATED') RETURNING id",
                Long.class, accountId, mode, req.seed(), req.configVersion());

        return ApiEnvelope.ok(new CreateMatchResp(matchId, req.seed(), req.configVersion(), "CREATED"), rid);
    }

    @GetMapping("/matches/{id}")
    public ApiEnvelope<Map<String, Object>> get(@PathVariable long id, HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = Long.parseLong(
                SecurityContextHolder.getContext().getAuthentication().getName());
        var rows = jdbc.queryForList(
                "SELECT id, account_id, mode, seed, config_version, status, created_at " +
                        "FROM match WHERE id = ? AND account_id = ?", id, accountId);
        if (rows.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "对局不存在或无权访问");
        }
        return ApiEnvelope.ok(rows.get(0), rid);
    }
    public record PrepareReq(long matchId, String commandType, long expectedAssetVersion, long goldCost) {}

    @PostMapping("/matches/{matchId}/prepare-command")
    public ApiEnvelope<Map<String, Object>> prepareCommand(
            @PathVariable long matchId,
            @RequestBody PrepareReq req,
            HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = Long.parseLong(
                SecurityContextHolder.getContext().getAuthentication().getName());

        // 校验对局归属
        var matches = jdbc.queryForList(
                "SELECT id, status, config_version FROM match WHERE id = ? AND account_id = ?",
                matchId, accountId);
        if (matches.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "对局不存在或无权访问");
        }

        // 服务端不信任前端算好的价格：D3 先做最小校验，价格后续由配置表给出
        if (req.goldCost() < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, "goldCost 非法");
        }

        // 乐观锁扣金币
        int updated = jdbc.update(
                "UPDATE player_asset SET gold = gold - ?, version = version + 1, updated_at = now() " +
                        "WHERE account_id = ? AND version = ? AND gold >= ?",
                req.goldCost(), accountId, req.expectedAssetVersion(), req.goldCost());

        if (updated == 0) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT,
                    "资产版本冲突或金币不足");
        }

        var asset = jdbc.queryForList(
                "SELECT account_id, gold, materials, version FROM player_asset WHERE account_id = ?", accountId);
        return ApiEnvelope.ok(Map.of(
                "matchId", matchId,
                "commandType", req.commandType(),
                "goldCost", req.goldCost(),
                "asset", asset.get(0)
        ), rid);
    }
}