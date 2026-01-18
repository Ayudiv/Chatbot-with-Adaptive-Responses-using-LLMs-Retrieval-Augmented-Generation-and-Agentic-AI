package com.ayush.ai.rag_service.rag_service.controller;


import com.ayush.ai.rag_service.rag_service.service.DocumentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rag")
public class RagController {

    private final DocumentService documentService;

    public RagController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/search")
    public List<String> search(
            @RequestParam String intent,
            @RequestBody String query
    ) {
        return documentService.search(query, intent);
    }
}

