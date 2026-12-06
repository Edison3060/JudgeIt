package io.muzoo.ssc.rescore.web;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.regex.Pattern;

import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Action;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Resource;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.SessionMutationGate;
import io.muzoo.ssc.rescore.security.SessionMutationGate.Kind;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.service.ImportAuditService;
import io.muzoo.ssc.rescore.service.ImportAuditService.UploadReceipt;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.TransactionException;

public final class ImportController {
    private static final Pattern JSON_BASENAME =
            Pattern.compile("[A-Za-z0-9][A-Za-z0-9_ -]{0,114}\\.json");

    public record ServerTarget(TrustedScope scope, long producerEngagementId) {
        public ServerTarget {
            Objects.requireNonNull(scope);
            if (producerEngagementId < 1) {
                throw new IllegalArgumentException("INVALID_PRODUCER_BINDING");
            }
        }
    }

    private final TenantGuard tenants;
    private final SessionMutationGate mutations;
    private final ImportAuditService imports;

    public ImportController(TenantGuard tenants, SessionMutationGate mutations, ImportAuditService imports) {
        this.tenants = Objects.requireNonNull(tenants);
        this.mutations = Objects.requireNonNull(mutations);
        this.imports = Objects.requireNonNull(imports);
    }

    public UploadReceipt upload(ServerTarget target, String sessionToken, String csrfToken,
                                String filename, String contentType, long declaredBytes, InputStream body) {
        TrustedScope scope = target.scope();
        tenants.require(sessionToken, Action.IMPORT_EVIDENCE, new Resource(scope.organizationId(),
                scope.clientId(), scope.engagementId(), false));
        if (filename == null || filename.length() > 120 || !JSON_BASENAME.matcher(filename).matches()) {
            throw new IllegalArgumentException("INVALID_UPLOAD_FILENAME");
        }
        if (declaredBytes > LegacyResearchParser.MAX_BYTES) {
            throw new IllegalArgumentException("PAYLOAD_TOO_LARGE");
        }
        try {
            var accepted = mutations.validate(sessionToken, csrfToken, "POST", Kind.UPLOAD,
                    contentType, declaredBytes, LegacyResearchParser.MAX_BYTES, body);
            return imports.importUpload(accepted.payload(), scope, target.producerEngagementId(),
                    accepted.identity().userId());
        } catch (DataAccessException | TransactionException failure) {
            throw new IllegalStateException("IMPORT_PERSISTENCE_FAILED");
        } catch (IOException failure) {
            throw new IllegalArgumentException("UPLOAD_READ_FAILED");
        }
    }
}
