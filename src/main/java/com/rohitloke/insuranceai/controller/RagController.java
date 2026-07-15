package com.rohitloke.insuranceai.controller;

import java.io.IOException;

import com.rohitloke.insuranceai.rag.service.RagService;
import com.rohitloke.insuranceai.rag.dto.ChatRequest;
import com.rohitloke.insuranceai.rag.dto.ChatResponse;
import com.rohitloke.insuranceai.rag.dto.IngestResponse;
import com.rohitloke.insuranceai.rag.ingestion.DocumentIngestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RagController {

    private final RagService ragService;
    private final DocumentIngestionService documentIngestionService;

    public RagController(RagService ragService, DocumentIngestionService documentIngestionService) {
        this.ragService = ragService;
        this.documentIngestionService = documentIngestionService;
    }

    @PostMapping("/api/rag/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        return ResponseEntity.ok(this.ragService.askQuestion(request.question()));
    }

    @PostMapping("/api/rag/ingest")
    public ResponseEntity<IngestResponse> ingest() throws IOException {
        return ResponseEntity.ok(this.documentIngestionService.ingestAll());
    }

}
