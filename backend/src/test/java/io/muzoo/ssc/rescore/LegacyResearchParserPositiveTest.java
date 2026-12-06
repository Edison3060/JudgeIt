package io.muzoo.ssc.rescore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyResearchParserPositiveTest {
    private final LegacyResearchParser parser = new LegacyResearchParser();

    private static byte[] fixture(String name) throws Exception {
        Path root = Path.of("fixtures", name);
        return Files.readAllBytes(Files.exists(root) ? root : Path.of("..", "fixtures", name));
    }

    @Test
    void readsUnversionedExportWithoutRewritingUuidOrInventingMissingEvidence() throws Exception {
        var batch = parser.stage(fixture("research-multilog.json"));
        assertEquals(42L, batch.sourceEngagementId());
        assertEquals("Synthetic engagement", batch.engagementName());
        assertEquals("2026-11-06T11:00:00Z", batch.exportedAt().toString());
        assertEquals(2, batch.selectedLogCount());
        assertEquals(4, batch.producerTotalLogCount());
        assertEquals(2, batch.omittedLogCount());
        assertEquals(64, batch.fileSha256().length());
        assertEquals(UUID.fromString("53f2d3a5-2a98-45ca-9ce5-8c78b9b21100"),
                batch.logs().get(0).sourceLogId());
        assertEquals(UUID.fromString("53f2d3a5-2a98-45ca-9ce5-8c78b9b21101"),
                batch.logs().get(1).sourceLogId());
        assertEquals("APPROVED", batch.logs().get(0).reviewState());
        assertEquals("EXPORTED", batch.logs().get(1).reviewState());
        assertEquals("screenshot.png", batch.logs().get(0).attachmentFilenames().get(0));
        assertTrue(batch.logs().get(0).rawLogJson().contains("\"result\":null"));
        assertTrue(batch.missingAttachmentBytes());
        assertNotEquals(batch.fileSha256(), batch.logs().get(0).logSha256());
        assertThrows(UnsupportedOperationException.class, () -> batch.logs().clear());
    }

    @Test
    void acceptsEmptyProducerExportWithoutClaimingExcludedLogs() throws Exception {
        var batch = parser.stage(fixture("research-empty.json"));
        assertEquals(0, batch.logs().size());
        assertEquals(0, batch.producerTotalLogCount());
        assertEquals(0, batch.omittedLogCount());
        assertFalse(batch.missingAttachmentBytes());
    }
}
