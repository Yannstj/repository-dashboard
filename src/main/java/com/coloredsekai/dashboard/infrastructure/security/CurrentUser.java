package com.coloredsekai.dashboard.infrastructure.security;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

// The authenticated user, identified by the "sub" claim (a UUID) of the validated Keycloak JWT.
// Only the persistence adapters use it: the domain and the use cases ignore who the user is
@Component
public class CurrentUser {

    // Owner of every row while authentication is disabled (AUTH_ENABLED=false)
    private static final UUID LOCAL_USER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final boolean authEnabled;

    CurrentUser(@Value("${app.auth.enabled:true}") boolean authEnabled) {
        this.authEnabled = authEnabled;
    }

    public UUID id() {
        if (!authEnabled) {
            return LOCAL_USER;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return UUID.fromString(jwt.getSubject());
        }
        // Unreachable behind SecurityConfig, which authenticates every data route
        throw new IllegalStateException("No authenticated user");
    }
}
