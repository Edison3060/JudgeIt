package io.muzoo.ssc.rescore;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LegacyResearchParserHostileTest {
    private final LegacyResearchParser parser = new LegacyResearchParser();

    private static String fixture() throws Exception {
        Path root = Path.of("fixtures", "research-multilog.json");
        return Files.readString(Files.exists(root) ? root
                : Path.of("..", "fixtures", "research-multilog.json"));
    }

    private void rejects(String json, String error) {
        LegacyResearchParser.InvalidPayload rejected = assertThrows(
                LegacyResearchParser.InvalidPayload.class,
                () -> parser.stage(json.getBytes(StandardCharsets.UTF_8)));
        assertEquals(error, rejected.code());
    }

    @Test
    void refusesMalformedDatesAndIncorrectScalarOrNestedTypes() throws Exception {
        String original = fixture();
        rejects(original.replace("2026-11-06T11:00:00Z", "2026-11-06T11:00:00"),
                "INVALID_TIMESTAMP");
        rejects(original.replace("\"engagementId\":42", "\"engagementId\":\"42\""),
                "INVALID_SOURCE_ENGAGEMENT");
        rejects(original.replace("\"tags\":[]", "\"tags\":[{}]"),
                "INVALID_TAGS");
        rejects(original.replace("\"result\":null", "\"result\":{\"unsafe\":\"nested\"}"),
                "INVALID_LOG_METADATA");
        rejects(original.replace("\"engagementName\":\"Synthetic engagement\",",
                "\"engagementName\":\"Synthetic engagement\",\"startDate\":3,"),
                "INVALID_METADATA");
    }

    @Test
    void refusesDuplicateJsonKeysAndSourceUuids() throws Exception {
        String original = fixture();
        rejects(original.replace("\"engagementId\":42",
                "\"engagementId\":42,\"engagementId\":43"), "INVALID_JSON");
        rejects(original.replace("53f2d3a5-2a98-45ca-9ce5-8c78b9b21101",
                "53f2d3a5-2a98-45ca-9ce5-8c78b9b21100"), "DUPLICATE_LOG_ID");
    }

    @Test
    void rejectsUnsupportedProducerVersionAndFakeAttachmentClaims() throws Exception {
        String original = fixture();
        rejects("{\"schemaVersion\":\"1\"," + original.substring(1),
                "UNSUPPORTED_PRODUCER_VERSION");
        rejects(original.replace("\"attachmentFilenames\":",
                "\"attachmentBytes\":{\"unverified\":true},\"attachmentFilenames\":"),
                "UNSUPPORTED_ATTACHMENT_CLAIM");
        rejects(original.replace("screenshot.png", "../screenshot.png"),
                "UNSAFE_ATTACHMENT_NAME");
    }

    @Test
    void refusesTruncatedMalformedUtf8AndOversizedInputsWithoutState() throws Exception {
        String original = fixture();
        rejects(original.substring(0, original.length() - 7), "INVALID_JSON");
        assertEquals("INVALID_JSON", assertThrows(LegacyResearchParser.InvalidPayload.class,
                () -> parser.stage(new byte[]{(byte) 0xc3, (byte) 0x28})).code());
        assertEquals("INVALID_SIZE", assertThrows(LegacyResearchParser.InvalidPayload.class,
                () -> parser.stage(new byte[LegacyResearchParser.MAX_BYTES + 1])).code());
        assertEquals("INVALID_SIZE", assertThrows(LegacyResearchParser.InvalidPayload.class,
                () -> parser.stage(new byte[0])).code());
    }
}
