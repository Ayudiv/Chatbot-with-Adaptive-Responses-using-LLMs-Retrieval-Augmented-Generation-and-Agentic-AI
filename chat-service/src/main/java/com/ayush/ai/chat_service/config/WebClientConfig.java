package com.ayush.ai.chat_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient llmWebClient(){
        return WebClient.builder().baseUrl("http://localhost:8081").build();
    }


    @Bean
    public WebClient ragWebClient(){
        return WebClient.builder().baseUrl("http://localhost:8083").build();
    }
}
