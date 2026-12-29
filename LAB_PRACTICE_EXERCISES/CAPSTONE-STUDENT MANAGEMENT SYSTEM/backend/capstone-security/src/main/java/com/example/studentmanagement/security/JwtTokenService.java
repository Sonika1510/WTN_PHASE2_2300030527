package com.example.studentmanagement.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class JwtTokenService {
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private final byte[] secret;
    private final ObjectMapper objectMapper;
    private final long validitySeconds;

    public JwtTokenService(String secret, ObjectMapper objectMapper, long validitySeconds) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes.");
        }
        this.objectMapper = objectMapper;
        this.validitySeconds = validitySeconds;
    }

    public String issue(String subject, String role, Long studentId) {
        try {
            long now = Instant.now().getEpochSecond();
            Map<String, Object> claims = new LinkedHashMap<>();
            claims.put("sub", subject);
            claims.put("role", role);
            claims.put("iat", now);
            claims.put("exp", now + validitySeconds);
            if (studentId != null) {
                claims.put("studentId", studentId);
            }
            String header = ENCODER.encodeToString(
                    objectMapper.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
            String payload = ENCODER.encodeToString(objectMapper.writeValueAsBytes(claims));
            String unsigned = header + "." + payload;
            return unsigned + "." + ENCODER.encodeToString(sign(unsigned));
        } catch (Exception exception) {
            throw new IllegalStateException("Could not issue access token.", exception);
        }
    }

    public TokenClaims verify(String token) {
        try {
            String[] parts = token.split("\\.", -1);
            if (parts.length != 3 || !MessageDigest.isEqual(
                    sign(parts[0] + "." + parts[1]), DECODER.decode(parts[2]))) {
                throw new IllegalArgumentException("Invalid access token.");
            }
            Map<String, Object> claims = objectMapper.readValue(
                    DECODER.decode(parts[1]), new TypeReference<>() {});
            long expiration = ((Number) claims.get("exp")).longValue();
            if (expiration <= Instant.now().getEpochSecond()) {
                throw new IllegalArgumentException("Access token has expired.");
            }
            String subject = (String) claims.get("sub");
            String role = (String) claims.get("role");
            if (subject == null || role == null) {
                throw new IllegalArgumentException("Access token is missing required claims.");
            }
            Object rawStudentId = claims.get("studentId");
            Long studentId = rawStudentId instanceof Number number ? number.longValue() : null;
            return new TokenClaims(subject, role, studentId, expiration);
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid access token.", exception);
        }
    }

    private byte[] sign(String value) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
        return mac.doFinal(value.getBytes(StandardCharsets.US_ASCII));
    }

    public record TokenClaims(String subject, String role, Long studentId, long expiresAt) {}
}
