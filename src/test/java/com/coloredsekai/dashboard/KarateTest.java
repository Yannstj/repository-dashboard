package com.coloredsekai.dashboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.intuit.karate.Results;
import com.intuit.karate.Runner;

// Démarre l'application réelle (Postgres jetable inclus) puis déroule les scénarios Karate dessus.
// Karate tourne dans la même JVM que l'application : c'est ce qui permet de mesurer la couverture Java.
@IntegrationTest
class KarateTest {

    @LocalServerPort
    private int port;

    @Test
    void habits() {
        run("habits");
    }

    @Test
    void entries() {
        run("entries");
    }

    @Test
    void checkIns() {
        run("checkins");
    }

    @Test
    void calendar() {
        run("calendar");
    }

    @Test
    void masterTodos() {
        run("master-todos");
    }

    @Test
    void planner() {
        run("planner");
    }

    @Test
    void journal() {
        run("journal");
    }

    @Test
    void priorityHabits() {
        run("priority-habits");
    }

    @Test
    void noteToSelf() {
        run("note-to-self");
    }

    @Test
    void goals() {
        run("goals");
    }

    @Test
    void visionBoard() {
        run("vision-board");
    }

    @Test
    void workoutRoutine() {
        run("workout-routine");
    }

    @Test
    void mealPlan() {
        run("meal-plan");
    }

    @Test
    void groceries() {
        run("groceries");
    }

    @Test
    void recipes() {
        run("recipes");
    }

    @Test
    void books() {
        run("books");
    }

    @Test
    void readingLists() {
        run("reading-lists");
    }

    @Test
    void media() {
        run("media");
    }

    @Test
    void web() {
        run("web");
    }

    private void run(String category) {
        // Le port est aléatoire : on le transmet aux features (common/config.feature) via une propriété système
        System.setProperty("app.baseUrl", "http://localhost:" + port);

        Results results = Runner.path("classpath:karate/" + category)
                // @ignore marque les features utilitaires (common/), appelées par les autres mais jamais lancées seules
                .tags("~@ignore")
                .reportDir("target/karate-reports/" + category)
                // Un seul thread : les scénarios partagent la même base
                .parallel(1);

        assertThat(results.getFailCount()).as(results.getErrorMessages()).isZero();
    }
}
