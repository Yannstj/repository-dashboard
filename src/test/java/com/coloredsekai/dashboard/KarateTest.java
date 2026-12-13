package com.coloredsekai.dashboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.intuit.karate.Results;
import com.intuit.karate.Runner;

// Démarre l'application réelle (Postgres jetable inclus) puis déroule tous les scénarios Karate dessus.
// Karate tourne dans la même JVM que l'application : c'est ce qui permet de mesurer la couverture Java.
@IntegrationTest
class KarateTest {

    @LocalServerPort
    private int port;

    @Test
    void allFeatures() {
        // Le port est aléatoire : on le transmet aux features (common/config.feature) via une propriété système
        System.setProperty("app.baseUrl", "http://localhost:" + port);

        Results results = Runner.path("classpath:karate")
                // @ignore marque les features utilitaires (common/), appelées par les autres mais jamais lancées seules
                .tags("~@ignore")
                .reportDir("target/karate-reports")
                // Un seul thread : les scénarios partagent la même base
                .parallel(1);

        assertThat(results.getFailCount()).as(results.getErrorMessages()).isZero();
    }
}
