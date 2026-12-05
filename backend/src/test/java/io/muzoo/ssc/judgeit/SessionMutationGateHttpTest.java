package io.muzoo.ssc.judgeit;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.muzoo.ssc.judgeit.security.SessionMutationGate;
import io.muzoo.ssc.judgeit.security.SessionRegistry;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SessionMutationGateHttpTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-11T00:00:00Z"), ZoneOffset.UTC);

    private static SessionRegistry sessions() {
        return new SessionRegistry(CLOCK, Duration.ofMinutes(30));
    }

    static SessionRegistry.Identity actor() {
        return new SessionRegistry.Identity(
                java.util.UUID.fromString("eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee"),
                java.util.UUID.fromString("11111111-1111-4111-8111-111111111111"));
    }

    static final class Harness implements AutoCloseable {
        private final HttpServer server;
        private final SessionMutationGate gate;
        final AtomicInteger accepted = new AtomicInteger();

        Harness(SessionMutationGate gate) throws IOException {
            this.gate = gate;
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/_test/mutate", this::handle);
            server.start();
        }

        private void handle(HttpExchange exchange) throws IOException {
            int code = 204;
            String message = "";
            try {
                String cookie = exchange.getRequestHeaders().getFirst("Cookie");
                String token = cookie != null && cookie.startsWith("ji_session=")
                        ? cookie.substring("ji_session=".length()) : null;
                String csrf = exchange.getRequestHeaders().getFirst("X-CSRF-Token");
                String media = exchange.getRequestHeaders().getFirst("Content-Type");
                String length = exchange.getRequestHeaders().getFirst("Content-Length");
                long declaredLength = length == null ? -1L : Long.parseLong(length);
                SessionMutationGate.Kind kind = "application/octet-stream".equals(media)
                        ? SessionMutationGate.Kind.UPLOAD : SessionMutationGate.Kind.JSON;
                SessionMutationGate.Accepted bytes = gate.validate(token, csrf,
                        exchange.getRequestMethod(), kind, media, declaredLength, exchange.getRequestBody());
                assertEquals(actor(), bytes.identity());
                accepted.incrementAndGet();
            } catch (SecurityException e) {
                message = e.getMessage();
                code = "UNAUTHENTICATED".equals(message) ? 401 :
                        "RATE_LIMITED".equals(message) ? 429 : 403;
            } catch (IllegalArgumentException e) {
                message = e.getMessage();
                code = "PAYLOAD_TOO_LARGE".equals(message) ? 413 : 400;
            } catch (Exception e) {
                message = "REQUEST_FAILED";
                code = 400;
            }
            byte[] body = message.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(code, code == 204 ? -1 : body.length);
            if (body.length > 0) {
                exchange.getResponseBody().write(body);
            }
            exchange.close();
        }

        HttpResponse<String> send(String method, String token, String csrf, String media,
                                  byte[] body) throws Exception {
            HttpRequest.Builder request = HttpRequest.newBuilder()
                    .uri(URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/_test/mutate"))
                    .timeout(Duration.ofSeconds(10)).header("Content-Type", media);
            if (token != null) {
                request.header("Cookie", "ji_session=" + token);
            }
            if (csrf != null) {
                request.header("X-CSRF-Token", csrf);
            }
            try (HttpClient client = HttpClient.newBuilder().build()) {
                return client.send(request.method(method, HttpRequest.BodyPublishers.ofByteArray(body)).build(),
                        HttpResponse.BodyHandlers.ofString());
            }
        }

        @Override
        public void close() {
            server.stop(0);
        }
    }

    @Test
    void allSupportedHttpMutationsWithBoundSessionCsrfReachTestHandler() throws Exception {
        SessionRegistry sessions = sessions();
        SessionMutationGate gate = new SessionMutationGate(sessions, CLOCK);
        String token = sessions.issue(actor()).token();
        String csrf = gate.csrfToken(token);
        try (Harness harness = new Harness(gate)) {
            for (String method : java.util.List.of("POST", "PUT", "PATCH", "DELETE")) {
                assertEquals(204, harness.send(method, token, csrf, "application/json",
                        "{}".getBytes(StandardCharsets.UTF_8)).statusCode(), method);
            }
            assertEquals(4, harness.accepted.get());
        }
    }

    @Test
    void allSupportedHttpMutationsWithoutCsrfFailBeforeHandler() throws Exception {
        SessionRegistry sessions = sessions();
        SessionMutationGate gate = new SessionMutationGate(sessions, CLOCK);
        String token = sessions.issue(actor()).token();
        try (Harness harness = new Harness(gate)) {
            for (String method : java.util.List.of("POST", "PUT", "PATCH", "DELETE")) {
                var response = harness.send(method, token, null, "application/json",
                        "{}".getBytes(StandardCharsets.UTF_8));
                assertEquals(403, response.statusCode(), method);
                assertEquals("CSRF_INVALID", response.body(), method);
            }
            assertEquals(0, harness.accepted.get());
        }
    }

    @Test
    void boundedBinaryUploadAndAcceptedBytesAreIndependentOfCallerMutation() throws Exception {
        SessionRegistry sessions = sessions();
        SessionMutationGate gate = new SessionMutationGate(sessions, CLOCK);
        String token = sessions.issue(actor()).token();
        String csrf = gate.csrfToken(token);
        byte[] body = new byte[] {1, 2, 3, 4};
        SessionMutationGate.Accepted accepted = gate.validate(token, csrf, "POST",
                SessionMutationGate.Kind.UPLOAD, "application/octet-stream", 4,
                new java.io.ByteArrayInputStream(body));
        body[0] = 99;
        assertArrayEquals(new byte[] {1, 2, 3, 4}, accepted.payload());
        byte[] fromRecord = accepted.payload();
        fromRecord[1] = 90;
        assertArrayEquals(new byte[] {1, 2, 3, 4}, accepted.payload());
        try (Harness harness = new Harness(gate)) {
            assertEquals(204, harness.send("POST", token, csrf, "application/octet-stream",
                    new byte[] {1, 2, 3, 4}).statusCode());
            assertEquals(1, harness.accepted.get());
        }
    }
}
