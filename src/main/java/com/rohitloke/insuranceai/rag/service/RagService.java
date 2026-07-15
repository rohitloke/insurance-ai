package com.rohitloke.insuranceai.rag.service;

import java.util.List;

import com.rohitloke.insuranceai.rag.dto.ChatResponse;
import com.rohitloke.insuranceai.rag.dto.SourceDocument;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final int topK;

    public RagService(ChatClient chatClient, VectorStore vectorStore, @Value("${app.rag.top-k}") int topK) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.topK = topK;
    }

    public ChatResponse askQuestion(String question) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("question must not be blank");
        }

        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(this.vectorStore)
                .searchRequest(SearchRequest.builder().topK(this.topK).build())
                .build();

        ChatClientResponse response = this.chatClient.prompt()
                .advisors(questionAnswerAdvisor)
                .user(question)
                .call()
                .chatClientResponse();

        String answer = response.chatResponse().getResult().getOutput().getText();
//        List<SourceDocument> sources = extractSources(response);

        return new ChatResponse(answer, null);
    }

    @SuppressWarnings("unchecked")
    private List<SourceDocument> extractSources(ChatClientResponse response) {
        Object retrieved = response.context().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
        if (!(retrieved instanceof List<?> documents)) {
            return List.of();
        }

        return ((List<Document>) documents).stream()
                .map(doc -> new SourceDocument(
                        String.valueOf(doc.getMetadata().get(PagePdfDocumentReader.METADATA_FILE_NAME)),
                        toPageNumber(doc.getMetadata().get(PagePdfDocumentReader.METADATA_START_PAGE_NUMBER)),
                        doc.getText(),
                        doc.getScore()))
                .toList();
    }

    private Integer toPageNumber(Object value) {
        return value instanceof Number number ? number.intValue() : null;
    }

}
