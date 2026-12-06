package io.muzoo.ssc.rescore.policy;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class AccessPolicy {
    private AccessPolicy() {}

    public enum Role {
        AUDITOR, LEAD_AUDITOR, VIEWER, CLIENT_VIEWER, ADMINISTRATOR
    }

    public enum Action {
        IMPORT_EVIDENCE, READ_SOURCE_EVIDENCE, REVIEW_FINDING, FINALIZE_FINDING, SCORE_FINDING,
        APPROVE_REPORT, READ_FINAL_REPORT, EXPORT_REMEDIATION, MANAGE_MEMBERSHIPS, OVERRIDE_FINDING_PRIORITY
    }

    public record Principal(UUID organizationId, Role role, Set<UUID> clientGrants, Set<UUID> engagementGrants) {
        public Principal {
            Objects.requireNonNull(organizationId, "organizationId");
            Objects.requireNonNull(role, "role");
            clientGrants = Set.copyOf(Objects.requireNonNull(clientGrants, "clientGrants"));
            engagementGrants = Set.copyOf(Objects.requireNonNull(engagementGrants, "engagementGrants"));
        }
    }

    public record Resource(UUID organizationId, UUID clientId, UUID engagementId, boolean finalizedReport) {
        public Resource {
            Objects.requireNonNull(organizationId, "organizationId");
        }
    }

    public static Role parseRole(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("UNKNOWN_ROLE");
        }
        try {
            return Role.valueOf(raw);
        } catch (IllegalArgumentException rejected) {
            throw new IllegalArgumentException("UNKNOWN_ROLE");
        }
    }

    public static boolean permits(Principal principal, Action action, Resource resource) {
        if (principal == null || action == null || resource == null) {
            return false;
        }
        if (!principal.organizationId().equals(resource.organizationId())) {
            return false;
        }
        if (action == Action.MANAGE_MEMBERSHIPS) {
            return principal.role() == Role.ADMINISTRATOR;
        }
        if (resource.clientId() == null || resource.engagementId() == null
                || !principal.clientGrants().contains(resource.clientId())
                || !principal.engagementGrants().contains(resource.engagementId())) {
            return false;
        }
        if (action == Action.READ_FINAL_REPORT && !resource.finalizedReport()) {
            return false;
        }
        return switch (principal.role()) {
            case LEAD_AUDITOR -> EnumSet.of(
                    Action.IMPORT_EVIDENCE, Action.READ_SOURCE_EVIDENCE,
                    Action.REVIEW_FINDING, Action.FINALIZE_FINDING, Action.SCORE_FINDING, Action.APPROVE_REPORT,
                    Action.READ_FINAL_REPORT, Action.EXPORT_REMEDIATION, Action.OVERRIDE_FINDING_PRIORITY).contains(action);
            case AUDITOR -> EnumSet.of(
                    Action.IMPORT_EVIDENCE, Action.READ_SOURCE_EVIDENCE,
                    Action.REVIEW_FINDING, Action.SCORE_FINDING, Action.READ_FINAL_REPORT).contains(action);
            case VIEWER, CLIENT_VIEWER -> action == Action.READ_FINAL_REPORT;
            case ADMINISTRATOR -> false;
        };
    }

    public static void require(Principal principal, Action action, Resource resource) {
        if (!permits(principal, action, resource)) {
            throw new SecurityException("ACCESS_DENIED");
        }
    }
}