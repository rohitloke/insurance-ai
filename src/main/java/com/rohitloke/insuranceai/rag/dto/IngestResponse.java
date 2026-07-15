package com.rohitloke.insuranceai.rag.dto;

import java.util.List;

public record IngestResponse(int filesProcessed, int chunksIndexed, List<String> files) {
}
