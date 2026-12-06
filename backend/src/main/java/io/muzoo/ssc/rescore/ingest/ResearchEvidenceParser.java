package io.muzoo.ssc.rescore.ingest;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

import org.springframework.stereotype.Component;
import tools.jackson.core.StreamReadConstraints;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@Component
public class ResearchEvidenceParser {

    public static final int MAX_BYTES = 2_000_000;

    private final JsonMapper mapper = JsonMapper.builder(
            JsonFactory.builder()
                    .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                    .streamReadConstraints(StreamReadConstraints.builder()
                            .maxNestingDepth(32)
                            .maxStringLength(1_000_000)
                            .maxTokenCount(200_000)
                            .build())
                    .build()).build();

    public record ParsedLog(
            UUID sourceLogId,
            String reviewState,
            String rawLogJson,
            String contentSha256,
            List<String> attachmentFilenames) {
        public ParsedLog {
            attachmentFilenames = List.copyOf(attachmentFilenames);
        }
    }

    public record ParsedImport(
            long sourceEngagementId,
            String engagementName,
            Instant exportedAt,
            int producerTotalLogCount,
            String fileSha256,
            List<ParsedLog> logs) {
        public ParsedImport {
            logs = List.copyOf(logs);
        }

        public int selectedLogCount() {
            return logs.size();
        }

        public int omittedLogCount() {
            return producerTotalLogCount - logs.size();
        }
    }

    public static final class InvalidPayload extends IllegalArgumentException {
        private final String code;

        public InvalidPayload(String code) {
            super(code);
            this.code = code;
        }

        public String code() {
            return code;
        }
    }

    public String normalizeFilename(String raw) {
        if (raw == null || raw.isBlank()) {
            return "evidence.json";
        }
        String name = raw.trim();
        if (name.length() < 6 || name.length() > 200 || name.contains("..")) {
            throw fail("INVALID_UPLOAD_FILENAME");
        }
        if (!name.toLowerCase(Locale.ROOT).endsWith(".json")) {
            throw fail("INVALID_UPLOAD_FILENAME");
        }
        char first = name.charAt(0);
        if (!isAlphaNum(first) && first != '_') {
            throw fail("INVALID_UPLOAD_FILENAME");
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            boolean allowed = isAlphaNum(c) || c == '.' || c == '_' || c == '-' || c == ' ';
            if (!allowed) {
                throw fail("INVALID_UPLOAD_FILENAME");
            }
        }
        return name;
    }

    public ParsedImport parse(byte[] raw) {
        if (raw == null || raw.length == 0 || raw.length > MAX_BYTES) {
            throw fail("INVALID_SIZE");
        }

        final JsonNode document;
        try {
            String json = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(raw))
                    .toString();
            document = mapper.readTree(json);
        } catch (CharacterCodingException | RuntimeException invalid) {
            throw fail("INVALID_JSON");
        }

        if (document == null || !document.isObject()) {
            throw fail("INVALID_ENVELOPE");
        }
        if (document.has("schemaVersion")) {
            throw fail("UNSUPPORTED_PRODUCER_VERSION");
        }

        long engagementId = positiveLong(document.get("engagementId"), "INVALID_SOURCE_ENGAGEMENT");
        String name = requiredText(document.get("engagementName"), "INVALID_ENGAGEMENT_NAME");
        if (name.isBlank()) {
            throw fail("INVALID_ENGAGEMENT_NAME");
        }
        Instant exportTime = timestamp(document.get("exportedAt"));
        int total = nonnegativeInt(document.get("totalLogCount"), "INVALID_TOTAL_COUNT");
        JsonNode logs = document.get("logs");
        if (logs == null || !logs.isArray() || logs.size() > 1000 || logs.size() > total) {
            throw fail("INVALID_LOG_COUNT");
        }

        for (String field : List.of("description", "leaderName", "allowedHours",
                "allowedTechniques", "forbiddenTechniques", "emergencyContacts", "outOfScope")) {
            nullableText(document.get(field), "INVALID_METADATA");
        }
        for (String field : List.of("startDate", "dueDate")) {
            JsonNode value = document.get(field);
            nullableText(value, "INVALID_METADATA");
            if (value != null && !value.isNull()) {
                try {
                    LocalDate.parse(value.asText());
                } catch (DateTimeParseException invalid) {
                    throw fail("INVALID_DATE");
                }
            }
        }
        JsonNode members = document.get("members");
        if (members != null && !members.isNull()) {
            if (!members.isArray() || members.size() > 1000) {
                throw fail("INVALID_MEMBERS");
            }
            for (JsonNode member : members) {
                if (!member.isObject()) {
                    throw fail("INVALID_MEMBERS");
                }
                for (String field : List.of("email", "displayName", "role")) {
                    nullableText(member.get(field), "INVALID_MEMBERS");
                }
            }
        }

        JsonNode targets = document.get("inScopeTargets");
        if (targets != null && !targets.isNull()) {
            if (!targets.isArray() || targets.size() > 1000) {
                throw fail("INVALID_TARGETS");
            }
            for (JsonNode target : targets) {
                if (!target.isTextual()) {
                    throw fail("INVALID_TARGETS");
                }
            }
        }

        List<ParsedLog> parsed = new ArrayList<>();
        Set<UUID> seenIds = new HashSet<>();
        for (JsonNode log : logs) {
            if (!(log instanceof ObjectNode logObject)) {
                throw fail("INVALID_LOG");
            }
            UUID sourceId = canonicalUuid(log.get("id"));
            if (!seenIds.add(sourceId)) {
                throw fail("DUPLICATE_LOG_ID");
            }
            timestamp(log.get("createdAt"));
            String state = requiredText(log.get("reviewState"), "LOG_NOT_EXPORTABLE");
            if (!"APPROVED".equals(state) && !"EXPORTED".equals(state)) {
                throw fail("LOG_NOT_EXPORTABLE");
            }

            for (String field : List.of("authorName", "activityType", "title", "description",
                    "result", "target", "toolUsed", "outcome", "codeBlock", "codeLanguage")) {
                nullableText(log.get(field), "INVALID_LOG_METADATA");
            }

            JsonNode tags = log.get("tags");
            if (tags != null && !tags.isNull()) {
                if (!tags.isArray() || tags.size() > 100) {
                    throw fail("INVALID_TAGS");
                }
                for (JsonNode tag : tags) {
                    if (!tag.isTextual()) {
                        throw fail("INVALID_TAGS");
                    }
                }
            }

            List<String> filenames = new ArrayList<>();
            JsonNode names = log.get("attachmentFilenames");
            if (names != null && !names.isNull()) {
                if (!names.isArray() || names.size() > 100) {
                    throw fail("INVALID_ATTACHMENTS");
                }
                for (JsonNode filename : names) {
                    if (!filename.isTextual()) {
                        throw fail("INVALID_ATTACHMENTS");
                    }
                    String value = filename.asText();
                    if (value.isEmpty() || value.length() > 255 || ".".equals(value)
                            || "..".equals(value) || value.indexOf('/') >= 0
                            || value.indexOf('\\') >= 0
                            || value.chars().anyMatch(c -> c < 32 || c == 127)) {
                        throw fail("UNSAFE_ATTACHMENT_NAME");
                    }
                    filenames.add(value);
                }
            }

            for (String field : List.of("attachmentBytes", "attachmentHashes",
                    "contentHash", "evidenceManifest")) {
                if (log.has(field)) {
                    throw fail("UNSUPPORTED_ATTACHMENT_CLAIM");
                }
            }

            String rawLog = mapper.writeValueAsString(logObject);
            String canonicalWithoutState = mapper.writeValueAsString(canonicalWithoutReviewState(logObject));
            parsed.add(new ParsedLog(
                    sourceId,
                    state,
                    rawLog,
                    sha256(canonicalWithoutState.getBytes(StandardCharsets.UTF_8)),
                    filenames));
        }

        return new ParsedImport(engagementId, name, exportTime, total, sha256(raw), parsed);
    }

    private JsonNode canonicalWithoutReviewState(ObjectNode logObject) {
        ObjectNode copy = logObject.deepCopy();
        copy.remove("reviewState");
        return canonicalSort(copy);
    }

    private JsonNode canonicalSort(JsonNode node) {
        if (node.isObject()) {
            ObjectNode sorted = mapper.createObjectNode();
            TreeMap<String, JsonNode> ordered = new TreeMap<>();
            for (Map.Entry<String, JsonNode> entry : node.properties()) {
                ordered.put(entry.getKey(), canonicalSort(entry.getValue()));
            }
            ordered.forEach(sorted::set);
            return sorted;
        }
        if (node.isArray()) {
            ArrayNode arr = mapper.createArrayNode();
            for (JsonNode child : node) {
                arr.add(canonicalSort(child));
            }
            return arr;
        }
        return node;
    }

    private static boolean isAlphaNum(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
    }

    private static long positiveLong(JsonNode node, String error) {
        if (node == null || !node.isIntegralNumber() || !node.canConvertToLong() || node.asLong() < 1) {
            throw fail(error);
        }
        return node.asLong();
    }

    private static int nonnegativeInt(JsonNode node, String error) {
        if (node == null || !node.isIntegralNumber() || !node.canConvertToInt() || node.asInt() < 0) {
            throw fail(error);
        }
        return node.asInt();
    }

    private static UUID canonicalUuid(JsonNode node) {
        if (node == null || !node.isTextual() || node.asText().length() != 36) {
            throw fail("INVALID_LOG_ID");
        }
        try {
            UUID id = UUID.fromString(node.asText());
            if (!id.toString().equalsIgnoreCase(node.asText())) {
                throw fail("INVALID_LOG_ID");
            }
            return id;
        } catch (IllegalArgumentException invalid) {
            throw fail("INVALID_LOG_ID");
        }
    }

    private static Instant timestamp(JsonNode node) {
        if (node == null || !node.isTextual()) {
            throw fail("INVALID_TIMESTAMP");
        }
        try {
            return OffsetDateTime.parse(node.asText()).toInstant();
        } catch (DateTimeParseException invalid) {
            throw fail("INVALID_TIMESTAMP");
        }
    }

    private static void nullableText(JsonNode node, String error) {
        if (node != null && !node.isNull() && !node.isTextual()) {
            throw fail(error);
        }
    }

    private static String requiredText(JsonNode node, String error) {
        if (node == null || !node.isTextual()) {
            throw fail(error);
        }
        return node.asText();
    }

    private static InvalidPayload fail(String code) {
        return new InvalidPayload(code);
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA256_UNAVAILABLE");
        }
    }
}
