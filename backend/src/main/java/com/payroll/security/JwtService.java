package com.payroll.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private static final String HEADER = ENCODER.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}"
            .getBytes(StandardCharsets.UTF_8));

    private final ObjectMapper objectMapper;
    private final String secret;
    private final long expirationSeconds;

    public JwtService(ObjectMapper objectMapper,
                      @Value("${app.jwt-secret}") String secret,
                      @Value("${app.jwt-expiration-seconds}") long expirationSeconds) {
        this.objectMapper = objectMapper;
        this.secret = secret;
        this.expirationSeconds = expirationSeconds;
    }

    @PostConstruct
    void validateConfiguration() {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("APP_JWT_SECRET must contain at least 32 bytes");
        }
        if (expirationSeconds < 60) {
            throw new IllegalStateException("APP_JWT_EXPIRATION_SECONDS must be at least 60");
        }
    }

    public String issue(String username, String role) {
        try {
            long expiresAt = Instant.now().getEpochSecond() + expirationSeconds;
            String payload = ENCODER.encodeToString(objectMapper.writeValueAsBytes(
                    Map.of("sub", username, "role", role, "exp", expiresAt)));
            String unsigned = HEADER + "." + payload;
            return unsigned + "." + sign(unsigned);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to issue authentication token", exception);
        }
    }

    public TokenClaims verify(String token) {
        try {
            String[] parts = token.split("\\.", -1);
            if (parts.length != 3 || !HEADER.equals(parts[0])) {
                return null;
            }
            String unsigned = parts[0] + "." + parts[1];
            if (!MessageDigest.isEqual(sign(unsigned).getBytes(StandardCharsets.US_ASCII),
                    parts[2].getBytes(StandardCharsets.US_ASCII))) {
                return null;
            }
            Map<?, ?> claims = objectMapper.readValue(DECODER.decode(parts[1]), Map.class);
            Object subject = claims.get("sub");
            Object role = claims.get("role");
            Object expiry = claims.get("exp");
            if (!(subject instanceof String username) || !(role instanceof String userRole)
                    || !(expiry instanceof Number expiryTime) || expiryTime.longValue() <= Instant.now().getEpochSecond()) {
                return null;
            }
            return new TokenClaims(username, userRole);
        } catch (Exception exception) {
            return null;
        }
    }

    private String sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return ENCODER.encodeToString(mac.doFinal(value.getBytes(StandardCharsets.US_ASCII)));
    }

    public record TokenClaims(String username, String role) {
    }
}
