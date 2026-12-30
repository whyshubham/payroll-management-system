package com.payroll.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    private final JwtService jwt = new JwtService(
            new ObjectMapper(),
            "test-secret-that-is-at-least-32-characters",
            3600);

    @Test
    void issuesAndVerifiesToken() {
        String token = jwt.issue("admin", "ADMIN");

        assertThat(jwt.verify(token))
                .extracting(JwtService.TokenClaims::username, JwtService.TokenClaims::role)
                .containsExactly("admin", "ADMIN");
    }

    @Test
    void rejectsMalformedAndTamperedTokens() {
        String token = jwt.issue("admin", "ADMIN");

        assertThat(jwt.verify("not.a.jwt")).isNull();
        assertThat(jwt.verify(token + "tampered")).isNull();
    }
}
