package com.lsy.beautyappointment.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 签发与解析。
 *
 * <p>令牌中只放用户ID、账号、角色和门店ID，不放密码等敏感信息；
 * 解析失败（过期、篡改、格式错误）统一返回 {@code null}，由过滤器决定是否放行。</p>
 */
@Slf4j
@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long expireMillis;

    public JwtUtil(JwtProperties properties) {
        this.secretKey = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
        this.expireMillis = properties.getExpireMinutes() * 60 * 1000;
    }

    /** 签发令牌 */
    public String generate(LoginUser user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("username", user.getUsername())
                .claim("nickname", user.getNickname())
                .claim("role", user.getRole())
                .claim("storeId", user.getStoreId())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expireMillis)))
                .signWith(secretKey)
                .compact();
    }

    /** 解析令牌，失败返回 null */
    public LoginUser parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Number storeId = claims.get("storeId", Number.class);
            return new LoginUser(
                    Long.valueOf(claims.getSubject()),
                    claims.get("username", String.class),
                    claims.get("nickname", String.class),
                    claims.get("role", String.class),
                    storeId == null ? null : storeId.longValue());
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("令牌解析失败：{}", e.getMessage());
            return null;
        }
    }

    /** 有效期（毫秒），返回给前端用于展示 */
    public long getExpireMillis() {
        return expireMillis;
    }
}
