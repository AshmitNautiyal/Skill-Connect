package com.skillconnect.common.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-for-unit-tests-only-0123456789";

    private final JwtService jwtService = new JwtService(SECRET, 60_000);

    @Test
    void generatedTokenCanBeParsedBack() {
        AuthenticatedUser user = new AuthenticatedUser(7L, "asha@example.com", "Asha", "STUDENT");

        AuthenticatedUser parsed = jwtService.parseToken(jwtService.generateToken(user));

        assertThat(parsed).isEqualTo(user);
        assertThat(parsed.isAdmin()).isFalse();
    }

    @Test
    void tokenSignedWithDifferentSecretIsRejected() {
        JwtService other = new JwtService("another-secret-key-that-is-long-enough-123", 60_000);
        String token = other.generateToken(new AuthenticatedUser(1L, "a@b.com", "A", "ADMIN"));

        assertThatThrownBy(() -> jwtService.parseToken(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = new JwtService(SECRET, -1_000);
        String token = shortLived.generateToken(new AuthenticatedUser(1L, "a@b.com", "A", "STUDENT"));

        assertThatThrownBy(() -> jwtService.parseToken(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void shortSecretIsRefused() {
        assertThatThrownBy(() -> new JwtService("too-short", 1000)).isInstanceOf(IllegalArgumentException.class);
    }
}
