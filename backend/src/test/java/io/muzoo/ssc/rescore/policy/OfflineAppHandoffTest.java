package io.muzoo.ssc.rescore.policy;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;

public final class OfflineAppHandoffTest {
    private static int count;

    private static void check(boolean accepted, String name) {
        if (!accepted) {
            throw new AssertionError(name);
        }
        count++;
    }

    private static void reject(Runnable action, String expected) {
        try {
            action.run();
        } catch (SecurityException | IllegalArgumentException failure) {
            check(expected.equals(failure.getMessage()), expected);
            return;
        }
        throw new AssertionError("did not reject " + expected);
    }

    public static void main(String[] args) {
        UUID org = UUID.randomUUID();
        UUID foreign = UUID.randomUUID();
        UUID client = UUID.randomUUID();
        UUID engagement = UUID.randomUUID();
        UUID originalId = UUID.randomUUID();
        var auditor = new AccessPolicy.Principal(org, AccessPolicy.Role.AUDITOR,
                Set.of(client), Set.of(engagement));
        var lead = new AccessPolicy.Principal(org, AccessPolicy.Role.LEAD_AUDITOR,
                Set.of(client), Set.of(engagement));
        var viewer = new AccessPolicy.Principal(org, AccessPolicy.Role.CLIENT_VIEWER,
                Set.of(client), Set.of(engagement));
        var scope = new AccessPolicy.Resource(org, client, engagement, true);
        byte[] raw = new byte[] { 123, 34, 105, 100, 34, 58, 49, 125 };
        var selected = new OfflineAppHandoff.SelectedResearchLog(originalId, "APPROVED", raw);
        var staged = OfflineAppHandoff.stageResearchLog(auditor, scope, "research-local", selected);
        check(staged.source().originalLogId().equals(originalId), "preserved upstream UUID");
        check(staged.source().owningOrganizationId().equals(org), "local organization");
        check(staged.source().issuerNamespace().equals("research-local"), "local issuer namespace");
        raw[0] = 0;
        byte[] accessor = staged.producerSnapshot();
        accessor[1] = 0;
        check(Arrays.equals(staged.producerSnapshot(),
                new byte[] {123, 34, 105, 100, 34, 58, 49, 125}), "no snapshot mutation");
        check(OfflineAppHandoff.stageResearchLog(auditor, scope, "research-local",
                new OfflineAppHandoff.SelectedResearchLog(originalId, "EXPORTED", new byte[] {1})) != null,
                "selected exported legacy log");
        reject(() -> new OfflineAppHandoff.SelectedResearchLog(originalId, "DRAFT", new byte[] {1}),
                "LOG_NOT_EXPORTABLE");
        reject(() -> new OfflineAppHandoff.SelectedResearchLog(originalId, "SUBMITTED", new byte[] {1}),
                "LOG_NOT_EXPORTABLE");
        reject(() -> new OfflineAppHandoff.SelectedResearchLog(originalId, "REJECTED", new byte[] {1}),
                "LOG_NOT_EXPORTABLE");
        reject(() -> new OfflineAppHandoff.SelectedResearchLog(originalId, "APPROVED", new byte[0]),
                "EMPTY_HANDOFF_PAYLOAD");
        reject(() -> OfflineAppHandoff.stageResearchLog(viewer, scope, "research-local", selected),
                "ACCESS_DENIED");
        reject(() -> OfflineAppHandoff.stageResearchLog(auditor,
                new AccessPolicy.Resource(foreign, client, engagement, true), "research-local", selected),
                "ACCESS_DENIED");
        reject(() -> OfflineAppHandoff.stageResearchLog(auditor, scope, "../bad", selected),
                "INVALID_ISSUER_NAMESPACE");
        byte[] outgoing = new byte[] {123, 125};
        var curated = new OfflineAppHandoff.CuratedRemediationJson(outgoing);
        byte[] exported = OfflineAppHandoff.stageResolveExport(lead, scope, curated);
        outgoing[0] = 0;
        exported[1] = 0;
        check(Arrays.equals(curated.json(), new byte[] {123, 125}), "curated output immutable");
        reject(() -> OfflineAppHandoff.stageResolveExport(auditor, scope, curated), "ACCESS_DENIED");
        reject(() -> OfflineAppHandoff.stageResolveExport(lead,
                new AccessPolicy.Resource(foreign, client, engagement, true), curated), "ACCESS_DENIED");
        reject(() -> new OfflineAppHandoff.CuratedRemediationJson(null), "EMPTY_HANDOFF_PAYLOAD");
        System.out.println("PASS " + count + " provisional offline adapter assertions");
    }
}
