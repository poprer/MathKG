package com.mathzy.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private final Key key;
    private final long expireMillis;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expireSeconds}") long expireSeconds
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMillis = expireSeconds * 1000L;
    }

    /**
     * 方案一：subject(sub) 只存 userId（数字字符串），
     * 其它信息用 claim 写入，避免 setClaims 覆盖 sub 的风险。
     */
    public String generateToken(Long userId, String username, String role) {
        long now = System.currentTimeMillis();
        Date issuedAt = new Date(now);
        Date expiresAt = new Date(now + expireMillis);

        return Jwts.builder()
                // ✅ sub = userId
                .setSubject(String.valueOf(userId))

                // ✅ 用 claim 逐个写入，避免 setClaims 覆盖 sub
                .claim("username", username)
                .claim("role", role)

                .setIssuedAt(issuedAt)
                .setExpiration(expiresAt)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }

    public Long getUserId(String token) {
        String sub = parse(token).getBody().getSubject();
        if (sub == null || sub.isBlank()) {
            throw new IllegalArgumentException("JWT subject(sub) is missing");
        }
        return Long.valueOf(sub);
    }

    public String getUsername(String token) {
        Object v = parse(token).getBody().get("username");
        return v == null ? null : v.toString();
    }

    public String getRole(String token) {
        Object v = parse(token).getBody().get("role");
        return v == null ? null : v.toString();
    }
}
