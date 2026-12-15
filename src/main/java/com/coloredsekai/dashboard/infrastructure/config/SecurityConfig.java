package com.coloredsekai.dashboard.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

// The API is an OAuth2 resource server: Keycloak authenticates the users and signs RS256 JWTs;
// the API only validates signature, issuer (spring.security.oauth2.resourceserver.jwt.issuer-uri) and expiration.
// AUTH_ENABLED=false (local use only) opens every route instead
@Configuration
class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationEntryPoint entryPoint,
            @Value("${app.auth.enabled:true}") boolean authEnabled,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}") String issuerUri) throws Exception {
        http
                // Bearer token in a header, no cookie: nothing for a CSRF attack to ride on
                .csrf(csrf -> csrf.disable()) // NOSONAR S4502: stateless API, Bearer token, no cookie
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Uses the CORS rules of CorsConfig; the preflight is answered before authentication
                .cors(Customizer.withDefaults())
                .headers(headers -> headers
                        .contentTypeOptions(Customizer.withDefaults())
                        .frameOptions(frame -> frame.deny())
                        // Only sent over HTTPS (ignored on plain HTTP)
                        .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000))
                        // The responses carry personal data: never cached
                        .cacheControl(Customizer.withDefaults())
                        .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.NO_REFERRER)));

        if (authEnabled) {
            // Without an issuer, the JWT decoder would not check the "iss" claim: refuse to start instead
            if (issuerUri.isBlank()) {
                throw new IllegalStateException("KEYCLOAK_ISSUER_URI is required when authentication is enabled");
            }
            http
                    .authorizeHttpRequests(requests -> requests
                            // The API documentation is public; the "Authorize" button of Swagger UI takes a token
                            .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                            .anyRequest().authenticated())
                    .oauth2ResourceServer(oauth2 -> oauth2
                            .jwt(Customizer.withDefaults())
                            .authenticationEntryPoint(entryPoint))
                    .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(entryPoint));
        } else {
            log.warn("Authentication is DISABLED (AUTH_ENABLED=false): the API is open to anyone who can reach it");
            http.authorizeHttpRequests(requests -> requests.anyRequest().permitAll());
        }
        return http.build();
    }
}
