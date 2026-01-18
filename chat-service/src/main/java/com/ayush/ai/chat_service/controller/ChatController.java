package com.ayush.ai.chat_service.controller;

import com.ayush.ai.chat_service.servcice.DecisionAgentService;
import com.ayush.ai.chat_service.servcice.QueryIntent;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/chat")
public class ChatController {


    private final WebClient llWebClient;
    private final WebClient ragWebClient;


    public ChatController( @Qualifier("llmWebClient") WebClient llmWebClient,
                           @Qualifier("ragWebClient") WebClient ragWebClient) {
        this.llWebClient = llmWebClient;
        this.ragWebClient = ragWebClient;
    }


    @PostMapping
    public Mono<String> chat(@RequestBody String message) {



        QueryIntent intent = DecisionAgentService.detectIntent(message);

        if (intent == QueryIntent.LLM) {
            return llWebClient.post()
                    .uri("/llm/generate")
                    .bodyValue(message)
                    .retrieve()
                    .bodyToMono(String.class);
        }


/*        if (DecisionAgentService.shouldUseRag(message)) {
            // Direct LLM call (no RAG)
            return llWebClient.post()
                    .uri("/llm/generate")
                    .bodyValue(message)
                    .retrieve()
                    .bodyToMono(String.class);
        }*/

        Mono<List> context = ragWebClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/rag/search")
                        .queryParam("intent", intent.name())
                        .build())
                .bodyValue(message)
                .retrieve()
                .bodyToMono(List.class);


        return context.flatMap(ctx -> {
            if (ctx == null || ctx.isEmpty()) {
                return llWebClient.post()
                        .uri("/llm/generate")
                        .bodyValue("Answer using this context:\n" + ctx + "\n\nQuestion:\n" + message)
                        .retrieve()
                        .bodyToMono(String.class);

            }

            String prompt = """
                    Answer the question using ONLY the context below.
                    If the answer is not present, say you don't know.
                    
                    Context:
                    %s
                    
                    Question:
                    %s
                    """.formatted(String.join("\n", ctx), message);


             return llWebClient.post()
                    .uri("/llm/generate")
                    .bodyValue(prompt)
                    .retrieve()
                    .bodyToMono(String.class);
        });
    }
}
