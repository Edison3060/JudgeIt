package io.muzoo.ssc.judgeit;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import io.muzoo.ssc.judgeit.web.dto.ApiEnvelope;
import io.muzoo.ssc.judgeit.web.dto.ApiError;
import io.muzoo.ssc.judgeit.web.dto.PageBounds;
import io.muzoo.ssc.judgeit.web.exception.ApiErrorKind;
import io.muzoo.ssc.judgeit.web.exception.ApiExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiContractTest {
    @Autowired JsonMapper mapper;
    @LocalServerPort int port;

    @Test
    void versionedDtoSerializesAndRoundTripsWithBoundedPage() {
        ApiEnvelope<PageBounds> success = ApiEnvelope.success(new PageBounds(0, 20, 1));
        String payload = mapper.writeValueAsString(success);
        JsonNode json = mapper.readTree(payload);
        assertEquals("v1", json.get("version").asText());
        assertEquals(0, json.get("data").get("page").asInt());
        assertEquals(20, json.get("data").get("size").asInt());
        assertEquals(1, json.get("data").get("total").asLong());
        assertTrue(json.has("error"));
        assertTrue(json.get("error").isNull());
        assertEquals(0, success.data().offset());
        ApiEnvelope<?> parsed = mapper.readValue(payload, ApiEnvelope.class);
        assertEquals("v1", parsed.version());
        assertNull(parsed.error());
        assertEquals(20, ((Number) ((java.util.Map<?, ?>) parsed.data()).get("size")).intValue());

        ResponseEntity<ApiEnvelope<Void>> failure = new ApiExceptionHandler().safe(ApiErrorKind.NOT_FOUND);
        assertEquals(404, failure.getStatusCode().value());
        String errorJson = mapper.writeValueAsString(failure.getBody());
        JsonNode error = mapper.readTree(errorJson);
        assertEquals("NOT_FOUND", error.get("error").get("code").asText());
        assertFalse(errorJson.contains("java.lang."));
    }

    @Test
    void liveHealthRemainsLegacyAndPrivateApiIsNotExposed() throws Exception {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()) {
            HttpRequest health = HttpRequest.newBuilder(URI.create(
                    "http://127.0.0.1:" + port + "/api/health"))
                    .timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> ok = client.send(health, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, ok.statusCode());
            assertEquals("{\"status\":\"UP\"}", ok.body());

            HttpRequest futurePrivate = HttpRequest.newBuilder(URI.create(
                    "http://127.0.0.1:" + port + "/api/v1/findings"))
                    .timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> denied = client.send(futurePrivate, HttpResponse.BodyHandlers.ofString());
            assertEquals(403, denied.statusCode());
            assertFalse(denied.body().contains("jdbc:"));
        }
    }
}
