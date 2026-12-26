package com.example.pixelblog.security;

import com.example.pixelblog.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/**
 * JWT 签发与解析（HS256）
 * <p>claims：sub = userId，username，role，iat，exp</p>
 */
@Component
public class JwtService {

    private static final String CLAIM_USERNAME = "username";
    private static final String CLAIM_ROLE = "role";

    private final SecretKey secretKey;
    private final long expirationSeconds;

    public JwtService(final AppProperties appProperties) {
        final AppProperties.Jwt jwt = appProperties.getJwt();
        this.secretKey = Keys.hmacShaKeyFor(jwt.getSecret().getBytes(StandardCharsets.UTF_8));
        this.expirationSeconds = jwt.getExpirationSeconds();
    }

    /**
     * 生成访问令牌
     */
    public String generateToken(final Long userId, final String username, final String role) {
        final Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(CLAIM_USERNAME, username)
                .claim(CLAIM_ROLE, role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expirationSeconds)))
                // 显式指定 HS256（否则 JJWT 会按密钥长度自动选择 HS384/HS512）
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 解析并校验令牌（签名、过期时间）
     *
     * @return 校验通过返回 claims；无效 / 过期 / 被篡改返回 Optional.empty()
     */
    public Optional<Claims> parseToken(final String token) {
        try {
            final Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.of(claims);
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Token 有效期（秒）
     */
    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}
