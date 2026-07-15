package com.rohitloke.insuranceai.rag.ingestion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.rag.ingest-on-startup", havingValue = "true")
public class IngestionStartupRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(IngestionStartupRunner.class);

    private final DocumentIngestionService documentIngestionService;

    public IngestionStartupRunner(DocumentIngestionService documentIngestionService) {
        this.documentIngestionService = documentIngestionService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("app.rag.ingest-on-startup=true, ingesting documents at startup");
        this.documentIngestionService.ingestAll();
    }

}
