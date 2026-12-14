package com.coloredsekai.dashboard.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

// Local use only (AUTH_ENABLED=false): every route is open and all data belongs to a fixed user.
// Never enable it on a deployed API
@Configuration
@ConditionalOnProperty(name = "app.auth.enabled", havingValue = "false")
class OpenSecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(OpenSecurityConfig.class);

    @Bean
    SecurityFilterChain openSecurityFilterChain(HttpSecurity http) throws Exception {
        log.warn("Authentication is DISABLED (AUTH_ENABLED=false): the API is open to anyone who can reach it");
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .build();
    }
}
