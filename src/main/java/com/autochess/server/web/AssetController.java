package com.autochess.server.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AssetController {

    private final JdbcTemplate jdbc;

    public AssetController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/assets/me")
    public ApiEnvelope<Map<String, Object>> me(HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = currentAccountId();
        var rows = jdbc.queryForList(
                "SELECT account_id, gold, materials, version FROM player_asset WHERE account_id = ?", accountId);
        if (rows.isEmpty()) {
            return ApiEnvelope.ok(Map.of("accountId", accountId, "gold", 0, "materials", 0, "version", 0), rid);
        }
        return ApiEnvelope.ok(rows.get(0), rid);
    }

    public record DevChangeReq(long expectedVersion, long goldDelta, long materialsDelta) {}

    @PostMapping("/dev/assets/change")
    public ApiEnvelope<Map<String, Object>> devChange(@RequestBody DevChangeReq req, HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        long accountId = currentAccountId();

        int updated = jdbc.update(
                "UPDATE player_asset SET gold = gold + ?, materials = materials + ?, version = version + 1, updated_at = now() " +
                        "WHERE account_id = ? AND version = ?",
                req.goldDelta(), req.materialsDelta(), accountId, req.expectedVersion());

        if (updated == 0) {
            throw new ApiException(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "资产版本冲突，请刷新后重试");
        }

        var rows = jdbc.queryForList(
                "SELECT account_id, gold, materials, version FROM player_asset WHERE account_id = ?", accountId);
        return ApiEnvelope.ok(rows.get(0), rid);
    }

    private long currentAccountId() {
        return Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getName());
    }
    @org.springframework.transaction.annotation.Transactional
    @PostMapping("/dev/tx-rollback")
    public ApiEnvelope<String> txRollback(HttpServletRequest http) {
        long accountId = currentAccountId();
        jdbc.update("UPDATE player_asset SET gold = gold + 100, version = version + 1 WHERE account_id = ?", accountId);
        throw new RuntimeException("模拟事务失败，应回滚");
    }
}