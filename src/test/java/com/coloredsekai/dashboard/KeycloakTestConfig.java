package com.coloredsekai.dashboard;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;

import dasniko.testcontainers.keycloak.KeycloakContainer;

@TestConfiguration(proxyBeanMethods = false)
class KeycloakTestConfig {

    // Imports the realm and the two test users; started once and shared by the whole Spring context
    @Bean(initMethod = "start", destroyMethod = "stop")
    KeycloakContainer keycloak() {
        return new KeycloakContainer("quay.io/keycloak/keycloak:26.6.0").withRealmImportFile("keycloak/realm-test.json");
    }

    // The issuer must match the "iss" claim of the tokens, which Keycloak derives from the URL used to request them
    @Bean
    DynamicPropertyRegistrar keycloakIssuer(KeycloakContainer keycloak) {
        return registry -> registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri",
                () -> keycloak.getAuthServerUrl() + "/realms/dashboard");
    }
}
