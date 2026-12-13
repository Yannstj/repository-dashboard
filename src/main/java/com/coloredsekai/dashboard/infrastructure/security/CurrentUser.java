package com.coloredsekai.dashboard.infrastructure.security;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

// The authenticated user, identified by the "sub" claim (a UUID) of the validated Keycloak JWT.
// Only the persistence adapters use it: the domain and the use cases ignore who the user is
@Component
public class CurrentUser {

    public UUID id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return UUID.fromString(jwt.getSubject());
        }
        // Unreachable behind SecurityConfig, which authenticates every data route
        throw new IllegalStateException("No authenticated user");
    }
}
