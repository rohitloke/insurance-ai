package com.rohitloke.insuranceai.rag.dto;

import java.util.List;

public record ChatResponse(String answer, List<SourceDocument> sources) {
}
