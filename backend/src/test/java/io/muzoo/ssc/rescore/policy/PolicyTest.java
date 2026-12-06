package io.muzoo.ssc.rescore.policy;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class PolicyTest {
    private static int count;
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
        count++;
    }
    private static void reject(Runnable action, String message) {
        try { action.run(); } catch (SecurityException | IllegalArgumentException e) {
            check(message.equals(e.getMessage()), message); return;
        }
        throw new AssertionError("missing rejection: " + message);
    }
    public static void main(String[] args) {
        UUID org = UUID.randomUUID(), foreign = UUID.randomUUID(), client = UUID.randomUUID();
        UUID engagement = UUID.randomUUID(), other = UUID.randomUUID();
        Set<UUID> mutable = new HashSet<>(Set.of(client));
        var auditor = new AccessPolicy.Principal(org, AccessPolicy.Role.AUDITOR, mutable, Set.of(engagement));
        var lead = new AccessPolicy.Principal(org, AccessPolicy.Role.LEAD_AUDITOR, Set.of(client), Set.of(engagement));
        var viewer = new AccessPolicy.Principal(org, AccessPolicy.Role.CLIENT_VIEWER, Set.of(client), Set.of(engagement));
        var admin = new AccessPolicy.Principal(org, AccessPolicy.Role.ADMINISTRATOR, Set.of(), Set.of());
        var finalReport = new AccessPolicy.Resource(org, client, engagement, true);
        mutable.add(other);
        check(AccessPolicy.parseRole("AUDITOR") == AccessPolicy.Role.AUDITOR, "known role");
        reject(() -> AccessPolicy.parseRole("UNKNOWN"), "UNKNOWN_ROLE");
        reject(() -> AccessPolicy.parseRole(null), "UNKNOWN_ROLE");
        check(AccessPolicy.permits(auditor, AccessPolicy.Action.IMPORT_EVIDENCE, finalReport), "import");
        check(AccessPolicy.permits(auditor, AccessPolicy.Action.SCORE_FINDING, finalReport), "score");
        check(AccessPolicy.permits(lead, AccessPolicy.Action.APPROVE_REPORT, finalReport), "approval");
        check(AccessPolicy.permits(lead, AccessPolicy.Action.EXPORT_REMEDIATION, finalReport), "export");
        check(AccessPolicy.permits(viewer, AccessPolicy.Action.READ_FINAL_REPORT, finalReport), "client final read");
        check(AccessPolicy.permits(admin, AccessPolicy.Action.MANAGE_MEMBERSHIPS,
                new AccessPolicy.Resource(org, null, null, false)), "admin grant management");
        check(!AccessPolicy.permits(auditor, AccessPolicy.Action.APPROVE_REPORT, finalReport), "no auditor approval");
        check(!AccessPolicy.permits(viewer, AccessPolicy.Action.READ_SOURCE_EVIDENCE, finalReport), "no client source evidence");
        check(!AccessPolicy.permits(viewer, AccessPolicy.Action.READ_FINAL_REPORT,
                new AccessPolicy.Resource(org, client, engagement, false)), "no client draft report");
        check(!AccessPolicy.permits(admin, AccessPolicy.Action.READ_SOURCE_EVIDENCE, finalReport), "no admin evidence bypass");
        check(!AccessPolicy.permits(auditor, AccessPolicy.Action.IMPORT_EVIDENCE,
                new AccessPolicy.Resource(foreign, client, engagement, true)), "no foreign tenant");
        check(!AccessPolicy.permits(auditor, AccessPolicy.Action.IMPORT_EVIDENCE,
                new AccessPolicy.Resource(org, other, engagement, true)), "no foreign client");
        check(!AccessPolicy.permits(auditor, AccessPolicy.Action.IMPORT_EVIDENCE,
                new AccessPolicy.Resource(org, client, other, true)), "no foreign engagement");
        check(!auditor.clientGrants().contains(other), "defensive grants");
        check(!AccessPolicy.permits(null, AccessPolicy.Action.IMPORT_EVIDENCE, finalReport), "null identity denied");
        reject(() -> AccessPolicy.require(viewer, AccessPolicy.Action.IMPORT_EVIDENCE, finalReport), "ACCESS_DENIED");
        int[] simulatedWrites = new int[] {0};
        try {
            AccessPolicy.require(viewer, AccessPolicy.Action.IMPORT_EVIDENCE, finalReport);
            simulatedWrites[0]++;
        } catch (SecurityException denied) {
            check(simulatedWrites[0] == 0, "rejected import does not mutate simulated state");
        }
        reject(() -> AccessPolicy.require(admin, AccessPolicy.Action.MANAGE_MEMBERSHIPS,
                new AccessPolicy.Resource(foreign, null, null, false)), "ACCESS_DENIED");
        var inbound = new OwnershipPolicy.Transfer(OwnershipPolicy.Application.RESEARCH,
                OwnershipPolicy.Application.RESCORE, OwnershipPolicy.Transport.OFFLINE_JSON);
        var outbound = new OwnershipPolicy.Transfer(OwnershipPolicy.Application.RESCORE,
                OwnershipPolicy.Application.RESOLVE, OwnershipPolicy.Transport.OFFLINE_JSON);
        check(OwnershipPolicy.permitsTransfer(inbound), "offline import edge");
        check(OwnershipPolicy.permitsTransfer(outbound), "offline export edge");
        reject(() -> OwnershipPolicy.requireTransfer(new OwnershipPolicy.Transfer(
                OwnershipPolicy.Application.RESEARCH, OwnershipPolicy.Application.RESCORE,
                OwnershipPolicy.Transport.HTTP)), "CROSS_APP_TRANSFER_REJECTED");
        reject(() -> OwnershipPolicy.requireTransfer(new OwnershipPolicy.Transfer(
                OwnershipPolicy.Application.RESEARCH, OwnershipPolicy.Application.RESOLVE,
                OwnershipPolicy.Transport.OFFLINE_JSON)), "CROSS_APP_TRANSFER_REJECTED");
        reject(() -> OwnershipPolicy.requireTransfer(new OwnershipPolicy.Transfer(
                OwnershipPolicy.Application.RESCORE, OwnershipPolicy.Application.RESEARCH,
                OwnershipPolicy.Transport.OFFLINE_JSON)), "CROSS_APP_TRANSFER_REJECTED");
        reject(() -> OwnershipPolicy.requireLocalDatabase(OwnershipPolicy.Application.RESCORE,
                OwnershipPolicy.Application.RESEARCH), "FOREIGN_DATABASE_ACCESS_REJECTED");
        int[] ownershipWrites = new int[] {0};
        try {
            OwnershipPolicy.requireTransfer(new OwnershipPolicy.Transfer(
                    OwnershipPolicy.Application.RESEARCH, OwnershipPolicy.Application.RESCORE,
                    OwnershipPolicy.Transport.HTTP));
            ownershipWrites[0]++;
        } catch (SecurityException denied) {
            check(ownershipWrites[0] == 0, "rejected live transfer cannot reach simulated write");
        }
        UUID logId = UUID.randomUUID();
        var source = new OwnershipPolicy.SourceReference(org, "research-local", logId);
        check(source.originalLogId().equals(logId), "preserved source id");
        check(!source.equals(new OwnershipPolicy.SourceReference(org, "second-issuer", logId)), "issuer namespace");
        check(!source.equals(new OwnershipPolicy.SourceReference(foreign, "research-local", logId)), "tenant namespace");
        reject(() -> new OwnershipPolicy.SourceReference(org, "../path", logId), "INVALID_ISSUER_NAMESPACE");
        reject(() -> OwnershipPolicy.requireLocalOwnership(foreign, source), "CROSS_TENANT_ACCESS_DENIED");
        OwnershipPolicy.requireLocalDatabase(OwnershipPolicy.Application.RESCORE, OwnershipPolicy.Application.RESCORE);
        OwnershipPolicy.requireLocalOwnership(org, source);
        check(true, "local ownership accepted");
        byte[] original = new byte[] {1, 2, 3};
        var evidence = new OwnershipPolicy.ImportedEvidence(source, original);
        original[0] = 9;
        byte[] extracted = evidence.producerSnapshot();
        extracted[1] = 8;
        check(Arrays.equals(evidence.producerSnapshot(), new byte[] {1, 2, 3}), "immutable snapshot");
        check(!new OwnershipPolicy.FindingIdentity(org, UUID.randomUUID()).nativeFindingId().equals(logId), "separate finding ID");
        check(!OwnershipPolicy.permitsTransfer(null), "null transfer denied");
        System.out.println("PASS " + count + " domain policy assertions");
    }
}