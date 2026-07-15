package com.rohitloke.insuranceai.rag.dto;

public record SourceDocument(String fileName, Integer pageNumber, String content, Double score) {
}
