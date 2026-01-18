package com.ayush.ai.rag_service.rag_service.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
public class EmbeddingService {

    private final WebClient webClient;

    public EmbeddingService(){
        this.webClient = WebClient.builder()
                .baseUrl("http://localhost:11434")
                .build();
    }

    public Mono<List<Double>> embed(String text) {
        return webClient.post()
                .uri("/api/embeddings")
                .bodyValue(Map.of(
                        "model", "nomic-embed-text",
                        "prompt", text
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .map(res -> (List<Double>) res.get("embedding"));
    }
}

