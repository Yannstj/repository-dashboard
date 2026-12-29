package com.coloredsekai.dashboard;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            // Values provided here so tests need no .env file (useful in CI);
            // the actual datasource comes from the container (PostgresTestConfig)
            "spring.datasource.url=jdbc:postgresql://unused",
            "spring.datasource.username=unused",
            "spring.datasource.password=unused",
            "app.cors.allowed-origins=http://localhost:5173",
            // Wiped by `mvn clean`
            "app.storage.images-dir=target/test-images",
            // Tests always run with authentication on, whatever AUTH_ENABLED says in the local .env
            "app.auth.enabled=true",
            // Spring Boot decides at startup whether to create the JwtDecoder, from this property: it must be
            // non-empty (a CI without .env gets an empty default). The real issuer comes from the Keycloak
            // container (KeycloakTestConfig) and replaces this value before the first request
            "spring.security.oauth2.resourceserver.jwt.issuer-uri=http://replaced-by-keycloak-test-config"
        })
@Import({PostgresTestConfig.class, KeycloakTestConfig.class})
public @interface IntegrationTest {
}
