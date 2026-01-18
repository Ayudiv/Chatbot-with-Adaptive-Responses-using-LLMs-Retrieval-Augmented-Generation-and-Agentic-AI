package com.ayush.ai.rag_service.rag_service.service;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class DocumentService {

    // Calls Ollama embedding API
    private final EmbeddingService embeddingService;


    // Stores vector embeddings for each document (same index as documents list)
    private final List<List<Double>> vectors = new ArrayList<>();

    private volatile boolean initialized = false;
    private final List<RagDocument> documents = new ArrayList<>();

    public DocumentService(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
        loadDocuments();
           }



    /**
     * Loads documents from classpath and generates embeddings
     */
    public void loadDocuments() {

        if (initialized) return;
        loadFile("SPRING","docs/springboot.txt");
        loadFile("MICROSERVICES","docs/microservices.txt");
        loadFile("RAG","docs/rag.txt");
        loadFile("LLM","docs/llm.txt");

        initialized = true;
        System.out.println("Documents loaded successfully");
    }

    /**
     * Reads a file from src/main/resources/docs/
     */
    private void loadFile(String type, String path) {
        try {
            ClassPathResource resource = new ClassPathResource(path);
            String content = new BufferedReader(
                    new InputStreamReader(resource.getInputStream())
            ).lines().reduce("", (a, b) -> a + b + "\n");

            documents.add(new RagDocument(type, content));

            embeddingService.embed(content)
                    .retry(5)
                    .blockOptional()
                    .ifPresent(vectors::add);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Vector-based semantic search
     */
    public List<String> search(String query, String intent) {

        List<Double> queryVector = embeddingService.embed(query).block();

        return documents.stream()
                // FILTER BY INTENT FIRST
                .filter(doc -> doc.type().equals(intent))
                //  THEN APPLY VECTOR SIMILARITY
                .filter(doc -> {
                    double score = cosineSimilarity(
                            vectors.get(documents.indexOf(doc)),
                            queryVector
                    );
                    return score > 0.45;
                })
                .sorted(Comparator.comparingDouble(
                        doc -> -cosineSimilarity(
                                vectors.get(documents.indexOf(doc)),
                                queryVector
                        )
                ))
                .limit(2)
                .map(RagDocument::content)
                .toList();
    }


    /**
     * Cosine similarity between two vectors
     */
    private double cosineSimilarity(List<Double> a, List<Double> b) {
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.size(); i++) {
            dot += a.get(i) * b.get(i);
            normA += Math.pow(a.get(i), 2);
            normB += Math.pow(b.get(i), 2);
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
