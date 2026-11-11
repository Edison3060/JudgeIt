package io.muzoo.ssc.judgeit.service;

import java.util.Objects;

import io.muzoo.ssc.judgeit.ingest.LegacyPLogItParser;
import io.muzoo.ssc.judgeit.repository.ImportRepository;
import io.muzoo.ssc.judgeit.repository.ImportRepository.ImportReceipt;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;

public final class ImportService {
    private final LegacyPLogItParser parser;
    private final ImportRepository journal;

    public ImportService(LegacyPLogItParser parser, ImportRepository journal) {
        this.parser = Objects.requireNonNull(parser);
        this.journal = Objects.requireNonNull(journal);
    }

    public ImportReceipt importOffline(byte[] sourceFile, TrustedScope serverResolvedScope) {
        Objects.requireNonNull(serverResolvedScope);
        return journal.record(serverResolvedScope, parser.stage(sourceFile));
    }
}
