import io.muzoo.ssc.patchit.ingest.TaskParser;
import io.muzoo.ssc.patchit.service.TaskImportService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public final class PatchItHandoffSmoke {
    private static final UUID TENANT = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID FINDING = UUID.fromString("33333333-3333-4333-8333-333333333333");
    private static final UUID SOURCE = UUID.fromString("44444444-4444-4444-8444-444444444444");
    private static final String ISSUER = "judgeit-synthetic";

    public static void main(String[] args) throws Exception {
        String projected = Files.readString(Path.of(args[0]));
        var parsed = new TaskParser().parse(projected, TENANT, ISSUER);
        require(parsed.tasks().stream().map(TaskParser.SourceTask::assetRef).toList()
                .equals(List.of("synthetic:server-a", "synthetic:server-b")), "asset references");
        for (var task : parsed.tasks()) {
            require(task.sourceFindingId().equals(FINDING), "finding UUID");
            require(task.sourceLogIds().equals(List.of(SOURCE)), "source UUID");
            require(task.cvssVector().equals("CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H"), "CVSS vector");
            require("2026-12-01T12:00:00Z".equals(task.dueAt()), "UTC deadline");
        }

        var store = new ImportServiceSmoke.Store();
        var service = new TaskImportService(store, true);
        var first = service.importValidatedInternal(TENANT, ISSUER, projected);
        require("PENDING_ASSET_REVIEW".equals(first.status()) && first.stagedRecordCount() == 2
                && !first.replayed(), "initial two-candidate receipt");
        require(store.reserveCalls == 1 && store.payloadWrites == 1 && store.candidateWrites == 2,
                "initial journal writes");
        System.out.println("PATCHIT_SYNTHETIC_CANDIDATES=2 UUIDS_VECTOR_DEADLINE_PRESERVED");

        var replay = service.importValidatedInternal(TENANT, ISSUER, projected);
        require(replay.replayed() && replay.importBatchId().equals(first.importBatchId())
                && replay.stagedRecordCount() == 2, "same batch receipt on repeat");
        String unknownVersion = projected.replace("patchit-judgeit/0", "patchit-judgeit/23");
        expectReject(() -> service.importValidatedInternal(TENANT, ISSUER, unknownVersion),
                "Unsupported import contract");
        String nativeExport = Files.readString(Path.of(args[1]));
        expectReject(() -> service.importValidatedInternal(TENANT, ISSUER, nativeExport),
                "Unexpected JSON object shape");
        require(store.reserveCalls == 2 && store.payloadWrites == 1 && store.candidateWrites == 2
                && store.byKey.size() == 1, "rejected inputs must leave one batch and two candidates");
        System.out.println("PATCHIT_REPLAY_REUSED_BATCH UNKNOWN_AND_NATIVE_REJECTED_NO_NEW_WRITES");
    }

    private static void expectReject(Runnable attempt, String message) {
        try {
            attempt.run();
            throw new AssertionError("expected rejection: " + message);
        } catch (IllegalArgumentException rejected) {
            require(message.equals(rejected.getMessage()), "rejection reason");
        }
    }

    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label);
        }
    }
}
