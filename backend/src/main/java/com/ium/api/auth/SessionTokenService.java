package com.ium.api.auth;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class SessionTokenService {
    private static final Base64.Encoder BASE64_URL = Base64.getUrlEncoder().withoutPadding();

    private final ObjectMapper objectMapper;
    private final AuthProperties properties;

    public SessionTokenService(ObjectMapper objectMapper, AuthProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    public IssuedSession issue(String userId) {
        long expiresAt = Instant.now().plusSeconds(properties.sessionTtlSeconds()).getEpochSecond();
        String header = encodeJson(Map.of("alg", "HS256", "typ", "JWT"));
        String payload = encodeJson(Map.of(
                "sub", userId,
                "iat", Instant.now().getEpochSecond(),
                "exp", expiresAt
        ));
        String signature = sign(header + "." + payload);
        return new IssuedSession(header + "." + payload + "." + signature, expiresAt);
    }

    private String encodeJson(Map<String, Object> value) {
        try {
            return BASE64_URL.encodeToString(objectMapper.writeValueAsBytes(value));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to encode session token", e);
        }
    }

    private String sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(properties.sessionSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return BASE64_URL.encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to sign session token", e);
        }
    }

    public record IssuedSession(String accessToken, long expiresAt) {
    }
}
