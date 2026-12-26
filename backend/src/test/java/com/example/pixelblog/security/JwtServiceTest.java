package com.example.pixelblog.security;

import com.example.pixelblog.config.AppProperties;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-key-with-at-least-32-bytes!!";
    private static final String OTHER_SECRET = "another-secret-key-with-at-least-32-bytes!!";

    private JwtService newService(final String secret, final long expirationSeconds) {
        final AppProperties properties = new AppProperties();
        properties.getJwt().setSecret(secret);
        properties.getJwt().setExpirationSeconds(expirationSeconds);
        return new JwtService(properties);
    }

    @Test
    void generateToken_thenParse_shouldContainExpectedClaims() {
        final JwtService jwtService = newService(SECRET, 3600);

        final String token = jwtService.generateToken(1L, "admin", "ADMIN");

        final Claims claims = jwtService.parseToken(token).orElseThrow();
        assertThat(claims.getSubject()).isEqualTo("1");
        assertThat(claims.get("username", String.class)).isEqualTo("admin");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
        assertThat(claims.getExpiration()).isAfter(new Date());

        // 算法固定为 HS256（见 JwtService 注释）
        final String header = new String(Base64.getUrlDecoder().decode(token.split("\\.")[0]),
                StandardCharsets.UTF_8);
        assertThat(header).contains("HS256");
    }

    @Test
    void parseToken_withTamperedToken_shouldReturnEmpty() {
        final JwtService jwtService = newService(SECRET, 3600);
        final String token = jwtService.generateToken(1L, "admin", "ADMIN");
        final String tampered = token.substring(0, token.length() - 4) + "AAAA";

        assertThat(jwtService.parseToken(tampered)).isEmpty();
    }

    @Test
    void parseToken_withExpiredToken_shouldReturnEmpty() {
        final JwtService expiredService = newService(SECRET, -60);
        final String token = expiredService.generateToken(1L, "admin", "ADMIN");

        assertThat(expiredService.parseToken(token)).isEmpty();
    }

    @Test
    void parseToken_withTokenSignedByOtherSecret_shouldReturnEmpty() {
        final String token = newService(SECRET, 3600).generateToken(1L, "admin", "ADMIN");

        assertThat(newService(OTHER_SECRET, 3600).parseToken(token)).isEmpty();
    }

    @Test
    void parseToken_withGarbage_shouldReturnEmpty() {
        final JwtService jwtService = newService(SECRET, 3600);

        assertThat(jwtService.parseToken("not-a-jwt")).isEmpty();
    }
}
