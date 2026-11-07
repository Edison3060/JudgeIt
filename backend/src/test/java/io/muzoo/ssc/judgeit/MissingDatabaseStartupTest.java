package io.muzoo.ssc.judgeit;

import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MissingDatabaseStartupTest {
    @Test
    void refusesStartupWithoutPostgresInsteadOfFallingBackToMemory() {
        long startedAt = System.nanoTime();
        RuntimeException failure = assertThrows(RuntimeException.class, () -> {
            try (var context = new SpringApplicationBuilder(JudgeItApplication.class)
                    .web(WebApplicationType.NONE)
                    .logStartupInfo(false)
                    .run("--spring.datasource.url=jdbc:postgresql://127.0.0.1:1/unavailable",
                            "--spring.datasource.username=invalid-synthetic",
                            "--spring.datasource.password=synthetic-secret-marker",
                            "--spring.datasource.hikari.connection-timeout=1000",
                            "--spring.flyway.connect-retries=0")) {
                throw new AssertionError("The missing database must prevent application startup");
            }
        });
        long elapsedSeconds = (System.nanoTime() - startedAt) / 1_000_000_000L;
        assertTrue(elapsedSeconds < 15, "failure startup should be bounded");
        assertFalse(String.valueOf(failure.getMessage()).contains("synthetic-secret-marker"));
    }
}
