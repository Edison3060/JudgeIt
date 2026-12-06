package io.muzoo.ssc.rescore.service;

import java.util.Objects;

import io.muzoo.ssc.rescore.ingest.LegacyResearchParser;
import io.muzoo.ssc.rescore.repository.ImportRepository;
import io.muzoo.ssc.rescore.repository.ImportRepository.ImportReceipt;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;

public final class ImportService {
    private final LegacyResearchParser parser;
    private final ImportRepository journal;

    public ImportService(LegacyResearchParser parser, ImportRepository journal) {
        this.parser = Objects.requireNonNull(parser);
        this.journal = Objects.requireNonNull(journal);
    }

    public ImportReceipt importOffline(byte[] sourceFile, TrustedScope serverResolvedScope) {
        Objects.requireNonNull(serverResolvedScope);
        return journal.record(serverResolvedScope, parser.stage(sourceFile));
    }
}
