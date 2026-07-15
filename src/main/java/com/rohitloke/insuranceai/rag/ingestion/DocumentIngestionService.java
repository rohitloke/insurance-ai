package com.rohitloke.insuranceai.rag.ingestion;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.rohitloke.insuranceai.rag.dto.IngestResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

@Service
public class DocumentIngestionService {

    private static final Logger log = LoggerFactory.getLogger(DocumentIngestionService.class);

    private final VectorStore vectorStore;
    private final String documentsLocation;
    private final int chunkSize;

    public DocumentIngestionService(VectorStore vectorStore,
            @Value("${app.rag.documents-location}") String documentsLocation,
            @Value("${app.rag.chunk-size}") int chunkSize) {
        this.vectorStore = vectorStore;
        this.documentsLocation = documentsLocation;
        this.chunkSize = chunkSize;
    }

    public IngestResponse ingestAll() throws IOException {
        Resource[] resources = new PathMatchingResourcePatternResolver().getResources(this.documentsLocation);
        TokenTextSplitter splitter = TokenTextSplitter.builder().withChunkSize(this.chunkSize).build();

        List<String> processedFiles = new ArrayList<>();
        int totalChunks = 0;

        for (Resource resource : resources) {
            String fileName = resource.getFilename();
            log.info("Ingesting document: {}", fileName);

            PagePdfDocumentReader reader = new PagePdfDocumentReader(resource);
            List<Document> pages = reader.get();
            List<Document> chunks = splitter.split(pages);

            this.vectorStore.add(chunks);

            processedFiles.add(fileName);
            totalChunks += chunks.size();
        }

        log.info("Ingestion complete: {} files, {} chunks", processedFiles.size(), totalChunks);
        return new IngestResponse(processedFiles.size(), totalChunks, processedFiles);
    }

}
