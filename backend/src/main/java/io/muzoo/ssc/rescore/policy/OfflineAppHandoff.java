package io.muzoo.ssc.rescore.policy;

import java.util.Objects;
import java.util.UUID;

public final class OfflineAppHandoff {
    private OfflineAppHandoff() {}

    public record SelectedResearchLog(UUID id, String reviewState, byte[] rawLogJson) {
        public SelectedResearchLog {
            Objects.requireNonNull(id, "id");
            if (!"APPROVED".equals(reviewState) && !"EXPORTED".equals(reviewState)) {
                throw new IllegalArgumentException("LOG_NOT_EXPORTABLE");
            }
            rawLogJson = copyNonempty(rawLogJson);
        }

        @Override
        public byte[] rawLogJson() {
            return rawLogJson.clone();
        }
    }

    public record CuratedRemediationJson(byte[] json) {
        public CuratedRemediationJson {
            json = copyNonempty(json);
        }

        @Override
        public byte[] json() {
            return json.clone();
        }
    }

    public static OwnershipPolicy.ImportedEvidence stageResearchLog(
            AccessPolicy.Principal principal,
            AccessPolicy.Resource target,
            String issuerNamespace,
            SelectedResearchLog selectedLog) {
        AccessPolicy.require(principal, AccessPolicy.Action.IMPORT_EVIDENCE, target);
        OwnershipPolicy.requireLocalDatabase(
                OwnershipPolicy.Application.RESCORE, OwnershipPolicy.Application.RESCORE);
        OwnershipPolicy.requireTransfer(new OwnershipPolicy.Transfer(
                OwnershipPolicy.Application.RESEARCH,
                OwnershipPolicy.Application.RESCORE,
                OwnershipPolicy.Transport.OFFLINE_JSON));
        Objects.requireNonNull(selectedLog, "selectedLog");
        var source = new OwnershipPolicy.SourceReference(
                target.organizationId(), issuerNamespace, selectedLog.id());
        return new OwnershipPolicy.ImportedEvidence(source, selectedLog.rawLogJson());
    }

    public static byte[] stageResolveExport(
            AccessPolicy.Principal principal,
            AccessPolicy.Resource target,
            CuratedRemediationJson curatedJson) {
        AccessPolicy.require(principal, AccessPolicy.Action.EXPORT_REMEDIATION, target);
        OwnershipPolicy.requireTransfer(new OwnershipPolicy.Transfer(
                OwnershipPolicy.Application.RESCORE,
                OwnershipPolicy.Application.RESOLVE,
                OwnershipPolicy.Transport.OFFLINE_JSON));
        Objects.requireNonNull(curatedJson, "curatedJson");
        return curatedJson.json();
    }

    private static byte[] copyNonempty(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("EMPTY_HANDOFF_PAYLOAD");
        }
        return bytes.clone();
    }
}
