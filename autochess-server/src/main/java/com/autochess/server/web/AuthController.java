package com.autochess.server.web;

import com.autochess.server.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final JdbcTemplate jdbc;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;

    public AuthController(JdbcTemplate jdbc, JwtService jwtService, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.jwtService = jwtService;
        this.encoder = encoder;
    }

    public record LoginReq(String username, String password) {}
    public record LoginResp(String token, long accountId, String username, String configVersion) {}

    @PostMapping("/auth/login")
    public ApiEnvelope<LoginResp> login(@RequestBody LoginReq req, HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        var rows = jdbc.queryForList(
                "SELECT id, username, password_hash FROM account WHERE username = ?", req.username());
        if (rows.isEmpty()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "账号或密码错误");
        }
        Map<String, Object> row = rows.get(0);
        String hash = (String) row.get("password_hash");
        if (!encoder.matches(req.password(), hash)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "账号或密码错误");
        }
        long id = ((Number) row.get("id")).longValue();
        String token = jwtService.issue(id, req.username());
        return ApiEnvelope.ok(new LoginResp(token, id, req.username(), "v0.0.4-D1"), rid);
    }

    @PostMapping("/dev/register")
    public ApiEnvelope<Map<String, Object>> devRegister(@RequestBody LoginReq req, HttpServletRequest http) {
        String rid = String.valueOf(http.getAttribute("requestId"));
        String hash = encoder.encode(req.password());
        jdbc.update("INSERT INTO account(username, password_hash) VALUES (?, ?) ON CONFLICT (username) DO NOTHING",
                req.username(), hash);
        return ApiEnvelope.ok(Map.of("username", req.username(), "created", true), rid);
    }
}