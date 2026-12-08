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
            // Valeurs fournies ici pour que les tests n'aient besoin d'aucun fichier .env (utile en CI) ;
            // la datasource réelle vient du conteneur (PostgresTestConfig)
            "spring.datasource.url=jdbc:postgresql://unused",
            "spring.datasource.username=unused",
            "spring.datasource.password=unused",
            "app.cors.allowed-origins=http://localhost:5173"
        })
@Import(PostgresTestConfig.class)
public @interface IntegrationTest {
}
