package com.ium.api.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Google login and app session APIs")
public class AuthController {
    private final GoogleAuthService googleAuth;

    public AuthController(GoogleAuthService googleAuth) {
        this.googleAuth = googleAuth;
    }

    @PostMapping("/google")
    @Operation(summary = "Google login", description = "Verifies a Google ID token, creates or updates the user, and returns an app session token.")
    GoogleAuthService.AuthResponse google(@Valid @RequestBody GoogleLoginRequest request) {
        return googleAuth.authenticate(request.idToken());
    }

    record GoogleLoginRequest(@NotBlank String idToken) {
    }
}
