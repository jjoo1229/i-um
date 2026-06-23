package com.ium.api.auth;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ium.api.user.UserAccount;
import com.ium.api.user.UserRepository;
import jakarta.validation.ValidationException;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoogleAuthService {
    private static final String GOOGLE_TOKEN_INFO_URL = "https://oauth2.googleapis.com/tokeninfo?id_token=";

    private final UserRepository users;
    private final SessionTokenService sessions;
    private final AuthProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public GoogleAuthService(
            UserRepository users,
            SessionTokenService sessions,
            AuthProperties properties,
            ObjectMapper objectMapper
    ) {
        this.users = users;
        this.sessions = sessions;
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newHttpClient();
    }

    @Transactional
    public AuthResponse authenticate(String idToken) {
        GoogleTokenPayload payload = verify(idToken);
        String userId = "google:" + payload.subject();
        String email = payload.email();
        String displayName = payload.name();
        if (displayName == null || displayName.isBlank()) {
            displayName = email != null ? email : "I-um user";
        }

        String finalDisplayName = displayName;
        UserAccount user = users.findById(userId)
                .map(existing -> {
                    existing.updateProfile(finalDisplayName, email);
                    return existing;
                })
                .orElseGet(() -> new UserAccount(userId, finalDisplayName, email));
        users.save(user);

        SessionTokenService.IssuedSession session = sessions.issue(user.getId());
        return new AuthResponse(
                session.accessToken(),
                session.expiresAt(),
                new UserProfile(user.getId(), user.getDisplayName(), user.getEmail())
        );
    }

    private GoogleTokenPayload verify(String idToken) {
        String googleClientId = properties.googleClientId();
        if (googleClientId == null || googleClientId.isBlank()) {
            throw new IllegalStateException("GOOGLE_CLIENT_ID is required for Google login");
        }

        try {
            String encodedToken = URLEncoder.encode(idToken, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder(URI.create(GOOGLE_TOKEN_INFO_URL + encodedToken))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ValidationException("Invalid Google ID token");
            }

            Map<String, String> claims = objectMapper.readValue(response.body(), new TypeReference<>() {
            });
            String audience = claims.get("aud");
            String subject = claims.get("sub");
            if (!googleClientId.equals(audience) || subject == null || subject.isBlank()) {
                throw new ValidationException("Invalid Google ID token audience or subject");
            }

            return new GoogleTokenPayload(
                    subject,
                    claims.get("email"),
                    claims.get("name")
            );
        } catch (IOException e) {
            throw new ValidationException("Failed to parse Google ID token response", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ValidationException("Google ID token verification was interrupted", e);
        }
    }


    private String maskClientId(String clientId) {
        if (clientId == null || clientId.isBlank()) {
            return "<blank>";
        }
        if (clientId.length() <= 32) {
            return "<short-or-invalid>";
        }
        return clientId.substring(0, 8) + "..." + clientId.substring(clientId.length() - 24);
    }
    public record AuthResponse(String accessToken, long expiresAt, UserProfile user) {
    }

    public record UserProfile(String id, String displayName, String email) {
    }

    private record GoogleTokenPayload(String subject, String email, String name) {
    }
}
