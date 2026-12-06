package io.muzoo.ssc.rescore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BootstrapHttpTest {
    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    UserDetailsService noBootstrapUsers;

    private HttpResponse<String> request(String method, String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build()) {
            return client.send(req, HttpResponse.BodyHandlers.ofString());
        }
    }

    @Test
    void contextUsesApprovedRuntime() {
        assertEquals(21, Runtime.version().feature());
        assertEquals("4.1.2", SpringBootVersion.getVersion());
        assertEquals(1, jdbc.queryForObject("SELECT 1", Integer.class));
    }

    @Test
    void noDefaultGeneratedDevelopmentIdentityIsCreated() {
        assertThrows(UsernameNotFoundException.class, () -> noBootstrapUsers.loadUserByUsername("user"));
    }

    @Test
    void healthReturnsOnlySafeStatusWhenDatabaseReady() throws Exception {
        HttpResponse<String> response = request("GET", "/api/health");
        assertEquals(200, response.statusCode());
        assertEquals("{\"status\":\"UP\"}", response.body());
    }

    @Test
    void privatePathsRemainDeniedBeforeAuthenticationPhase() throws Exception {
        HttpResponse<String> response = request("GET", "/api/private");
        assertEquals(403, response.statusCode());
        assertFalse(response.body().contains("jdbc:"));
        assertFalse(response.body().toLowerCase().contains("stacktrace"));
    }

    @Test
    void sourceEvidenceHttpStaysClosedForReadsAndMutations() throws Exception {
        String path = "/api/v1/evidence/53f2d3a5-2a98-45ca-9ce5-8c78b9b21100";
        for (String method : java.util.List.of("GET", "POST", "PUT", "PATCH", "DELETE")) {
            var response = request(method, path);
            assertEquals(403, response.statusCode(), method);
            assertFalse(response.body().contains("Sample finding"));
        }
    }

    @Test
    void nonSafeMethodsCannotBypassHealthOnlyPolicy() throws Exception {
        HttpResponse<String> response = request("POST", "/api/health");
        assertEquals(403, response.statusCode());
        assertTrue(response.body().length() < 4096);
    }
}
