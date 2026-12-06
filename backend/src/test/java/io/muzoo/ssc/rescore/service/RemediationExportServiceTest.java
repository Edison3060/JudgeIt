package io.muzoo.ssc.rescore.service;

import io.muzoo.ssc.rescore.domain.FindingIdentity;
import io.muzoo.ssc.rescore.domain.FindingSourceLink;
import io.muzoo.ssc.rescore.domain.SourceLogIdentity;
import io.muzoo.ssc.rescore.service.RemediationExportService.AssetBinding;
import io.muzoo.ssc.rescore.service.RemediationExportService.FindingSelection;
import io.muzoo.ssc.rescore.service.RemediationExportService.Scope;
import io.muzoo.ssc.rescore.service.RemediationExportService.TaskIdentity;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RemediationExportServiceTest {
    private static final UUID ORGANIZATION = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID CLIENT = UUID.fromString("22222222-2222-4222-8222-222222222220");
    private static final UUID FINDING = UUID.fromString("33333333-3333-4333-8333-333333333333");
    private static final UUID LOG = UUID.fromString("44444444-4444-4444-8444-444444444444");
    private static final UUID ASSET_A = UUID.fromString("55555555-5555-4555-8555-555555555551");
    private static final UUID ASSET_B = UUID.fromString("55555555-5555-4555-8555-555555555552");
    private static final UUID ENGAGEMENT = UUID.fromString("66666666-6666-4666-8666-666666666666");
    private static final Scope SCOPE = new Scope(ORGANIZATION, CLIENT);
    private static final FindingIdentity IDENTITY = new FindingIdentity(ORGANIZATION, CLIENT, FINDING);
    private static final FindingSourceLink LINK = new FindingSourceLink(
            IDENTITY, new SourceLogIdentity(ORGANIZATION, CLIENT, ENGAGEMENT, "research-synthetic", LOG));
    private static final FindingSelection SELECTION = new FindingSelection(IDENTITY, List.of(LINK), List.of(ASSET_A, ASSET_B));
    private static final AssetBinding BINDING_A = new AssetBinding(SCOPE, ASSET_A, "synthetic:server-a");
    private static final AssetBinding BINDING_B = new AssetBinding(SCOPE, ASSET_B, "synthetic:server-b");
    private final RemediationExportService service = new RemediationExportService();

    @Test
    void keepsTheSameFindingAndOriginalLogOnTwoDistinctAssets() {
        assertEquals(List.of(
                new TaskIdentity(FINDING, List.of(LOG), "synthetic:server-a"),
                new TaskIdentity(FINDING, List.of(LOG), "synthetic:server-b")),
                service.projectIdentities(SCOPE, List.of(SELECTION), List.of(BINDING_B, BINDING_A)));
    }

    @Test
    void rejectsAmbiguousMappingsInEitherDirectionWithoutChangingSubsequentResults() {
        var expected = service.projectIdentities(SCOPE, List.of(SELECTION), List.of(BINDING_A, BINDING_B));
        assertRejected("AMBIGUOUS_ASSET_BINDING", List.of(SELECTION), List.of(
                BINDING_A, new AssetBinding(SCOPE, ASSET_A, "synthetic:alternate")));
        assertRejected("AMBIGUOUS_ASSET_BINDING", List.of(SELECTION), List.of(
                BINDING_A, new AssetBinding(SCOPE, ASSET_B, BINDING_A.assetRef())));
        assertEquals(expected, service.projectIdentities(SCOPE, List.of(SELECTION), List.of(BINDING_A, BINDING_B)));
        assertThrows(UnsupportedOperationException.class, () -> expected.getFirst().sourceLogIds().clear());
        assertThrows(UnsupportedOperationException.class, expected::clear);
    }

    @Test
    void rejectsRepeatedFindingAssetsBindingsAndSourceIds() {
        var bindings = List.of(BINDING_A, BINDING_B);
        assertRejected("DUPLICATE_ASSET_BINDING", List.of(SELECTION), List.of(BINDING_A, BINDING_A));
        assertRejected("DUPLICATE_FINDING_ID", List.of(SELECTION, SELECTION), bindings);
        var repeatedAsset = new FindingSelection(IDENTITY, List.of(LINK), List.of(ASSET_A, ASSET_A));
        assertRejected("DUPLICATE_FINDING_ASSET", List.of(repeatedAsset), bindings);
        var otherSource = new SourceLogIdentity(ORGANIZATION, CLIENT, ENGAGEMENT, "other-research", LOG);
        var repeatedLog = new FindingSelection(IDENTITY,
                List.of(LINK, new FindingSourceLink(IDENTITY, otherSource)), List.of(ASSET_A));
        assertRejected("DUPLICATE_SOURCE_LOG_ID", List.of(repeatedLog), bindings);
    }

    @Test
    void rejectsForeignFindingsAndWrongProvenanceWithoutUsingForeignBindings() {
        var otherClient = new UUID(0, 5);
        var otherScope = new Scope(ORGANIZATION, otherClient);
        var otherIdentity = new FindingIdentity(ORGANIZATION, otherClient, FINDING);
        var otherLink = new FindingSourceLink(otherIdentity,
                new SourceLogIdentity(ORGANIZATION, otherClient, ENGAGEMENT, "research-synthetic", LOG));
        assertRejected("INVALID_FINDING_SCOPE",
                List.of(new FindingSelection(otherIdentity, List.of(otherLink), List.of(ASSET_A))), List.of(BINDING_A));
        assertRejected("INVALID_FINDING_SOURCE_LINK",
                List.of(new FindingSelection(IDENTITY, List.of(otherLink), List.of(ASSET_A))), List.of(BINDING_A));
        assertRejected("UNRESOLVED_ASSET_BINDING", List.of(SELECTION), List.of(
                BINDING_A, new AssetBinding(otherScope, ASSET_B, "synthetic:foreign")));
    }

    private void assertRejected(String reason, List<FindingSelection> selections, List<AssetBinding> bindings) {
        var error = assertThrows(IllegalArgumentException.class,
                () -> service.projectIdentities(SCOPE, selections, bindings));
        assertEquals(reason, error.getMessage());
    }
}
