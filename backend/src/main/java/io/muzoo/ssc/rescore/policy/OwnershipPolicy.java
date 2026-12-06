package io.muzoo.ssc.rescore.policy;

import java.util.Objects;
import java.util.UUID;

public final class OwnershipPolicy {
    private OwnershipPolicy() {}

    public enum Application {
        RESEARCH, RESCORE, RESOLVE, RESULT
    }

    public enum Transport {
        OFFLINE_JSON, HTTP, DIRECT_DATABASE
    }

    public record Transfer(Application sender, Application receiver, Transport transport) {
        public Transfer {
            Objects.requireNonNull(sender, "sender");
            Objects.requireNonNull(receiver, "receiver");
            Objects.requireNonNull(transport, "transport");
        }
    }

    public record SourceReference(UUID owningOrganizationId, String issuerNamespace, UUID originalLogId) {
        public SourceReference {
            Objects.requireNonNull(owningOrganizationId, "owningOrganizationId");
            Objects.requireNonNull(originalLogId, "originalLogId");
            if (issuerNamespace == null || !issuerNamespace.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,79}")) {
                throw new IllegalArgumentException("INVALID_ISSUER_NAMESPACE");
            }
        }
    }

    public record ImportedEvidence(SourceReference source, byte[] producerSnapshot) {
        public ImportedEvidence {
            Objects.requireNonNull(source, "source");
            producerSnapshot = Objects.requireNonNull(producerSnapshot, "producerSnapshot").clone();
        }

        @Override
        public byte[] producerSnapshot() {
            return producerSnapshot.clone();
        }
    }

    public record FindingIdentity(UUID owningOrganizationId, UUID nativeFindingId) {
        public FindingIdentity {
            Objects.requireNonNull(owningOrganizationId, "owningOrganizationId");
            Objects.requireNonNull(nativeFindingId, "nativeFindingId");
        }
    }

    public static boolean permitsTransfer(Transfer transfer) {
        if (transfer == null || transfer.transport() != Transport.OFFLINE_JSON) {
            return false;
        }
        return transfer.sender() == Application.RESEARCH && transfer.receiver() == Application.RESCORE
                || transfer.sender() == Application.RESCORE && transfer.receiver() == Application.RESOLVE;
    }

    public static void requireTransfer(Transfer transfer) {
        if (!permitsTransfer(transfer)) {
            throw new SecurityException("CROSS_APP_TRANSFER_REJECTED");
        }
    }

    public static void requireLocalDatabase(Application actor, Application databaseOwner) {
        if (actor != Application.RESCORE || databaseOwner != Application.RESCORE) {
            throw new SecurityException("FOREIGN_DATABASE_ACCESS_REJECTED");
        }
    }

    public static void requireLocalOwnership(UUID requesterOrganizationId, SourceReference evidence) {
        if (requesterOrganizationId == null || evidence == null
                || !requesterOrganizationId.equals(evidence.owningOrganizationId())) {
            throw new SecurityException("CROSS_TENANT_ACCESS_DENIED");
        }
    }
}