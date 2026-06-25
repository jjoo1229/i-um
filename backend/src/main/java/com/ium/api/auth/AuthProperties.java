package com.ium.api.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.auth")
public record AuthProperties(
        String googleClientId,
        String sessionSecret,
        long sessionTtlSeconds
) {
}
