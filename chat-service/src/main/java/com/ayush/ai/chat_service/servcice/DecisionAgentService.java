package com.ayush.ai.chat_service.servcice;

import java.util.List;

public class DecisionAgentService {

    public static QueryIntent detectIntent(String query) {

        String q = query.toLowerCase();

        if (q.contains("rag") || q.contains("retrieval")) {
            return QueryIntent.RAG;
        }

        if (q.contains("microservice")) {
            return QueryIntent.MICROSERVICES;
        }

        if (q.contains("spring")) {
            return QueryIntent.SPRING;
        }

        return QueryIntent.LLM;
    }


        // Simple heuristic-based agent
        public static boolean shouldUseRag(String userQuery) {

            String q = userQuery.toLowerCase();

            return q.contains("explain")
                    || q.contains("define")
                    || q.contains("how")
                    || q.contains("rag")
                    || q.contains("spring");
        }

        public static boolean hasUsefulContext(List<String> contexts) {
            return contexts != null && !contexts.isEmpty();
        }
    }


