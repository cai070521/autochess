package com.autochess.server.idempotency;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Component
public class IdempotencyFilter extends OncePerRequestFilter {

    private final IdempotencyService idempotencyService;

    public IdempotencyFilter(IdempotencyService idempotencyService) {
        this.idempotencyService = idempotencyService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String method = request.getMethod();
        boolean write = "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method) || "DELETE".equals(method);
        String key = request.getHeader("Idempotency-Key");
        return !write || key == null || key.isBlank()
                || request.getRequestURI().startsWith("/api/v1/auth/login")
                || request.getRequestURI().startsWith("/api/v1/dev/register");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String key = req.getHeader("Idempotency-Key");
        long accountId = currentAccountId();
        String endpoint = req.getMethod() + " " + req.getRequestURI();
        String requestHash = sha256(req, key);

        IdempotencyService.Record existing = idempotencyService.find(key, accountId, endpoint);
        if (existing != null && existing.requestHash().equals(requestHash)) {
            res.setStatus(200);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write(existing.responseJson());
            return;
        }

        ContentCachingResponseWrapper wrapper = new ContentCachingResponseWrapper(res);
        chain.doFilter(req, wrapper);

        String body = new String(wrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
        wrapper.copyBodyToResponse();

        if (wrapper.getStatus() >= 200 && wrapper.getStatus() < 300 && !body.isBlank()) {
            idempotencyService.save(key, accountId, endpoint, requestHash, body);
        }
    }

    private long currentAccountId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null || "anonymousUser".equals(auth.getName())) return 0L;
        try { return Long.parseLong(auth.getName()); } catch (Exception e) { return 0L; }
    }

    private String sha256(HttpServletRequest req, String key) {
        String src = req.getMethod() + "|" + req.getRequestURI() + "|" + key;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(src.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}