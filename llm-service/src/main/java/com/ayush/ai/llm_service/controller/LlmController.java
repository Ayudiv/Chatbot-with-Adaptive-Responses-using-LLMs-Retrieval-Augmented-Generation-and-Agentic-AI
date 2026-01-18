package com.ayush.ai.llm_service.controller;


import com.ayush.ai.llm_service.service.LlamaService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/llm")
public class LlmController {

    private final LlamaService llamaService;

    public LlmController(LlamaService llamaService) {
        this.llamaService = llamaService;
    }

    @PostMapping("/generate")
    public Mono<String> generate(@RequestBody String prompt) {
        return llamaService.generate(prompt);
    }
}
