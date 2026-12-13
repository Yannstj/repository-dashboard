package com.coloredsekai.dashboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.intuit.karate.Results;
import com.intuit.karate.Runner;

import dasniko.testcontainers.keycloak.KeycloakContainer;

// Starts the real application (disposable Postgres and Keycloak included) then runs all Karate scenarios against it.
// Karate runs in the same JVM as the application: this is what allows measuring Java coverage.
@IntegrationTest
class KarateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private KeycloakContainer keycloak;

    @Test
    void allFeatures() {
        // The port is random: it is passed to the features (common/config.feature) via a system property
        System.setProperty("app.baseUrl", "http://localhost:" + port);
        // Same URL as the issuer of the API: tokens must carry that "iss"
        System.setProperty("app.keycloakUrl", keycloak.getAuthServerUrl());

        Results results = Runner.path("classpath:karate")
                // @ignore marks the utility features (common/), called by the others but never run on their own
                .tags("~@ignore")
                .reportDir("target/karate-reports")
                // Single thread: scenarios share the same database
                .parallel(1);

        assertThat(results.getFailCount()).as(results.getErrorMessages()).isZero();
    }
}
