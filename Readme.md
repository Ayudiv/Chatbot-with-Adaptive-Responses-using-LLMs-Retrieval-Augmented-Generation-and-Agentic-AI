# Adaptive AI Chatbot (RAG + LLM)

A microservices-based AI chatbot using:
- Spring Boot
- Retrieval Augmented Generation (RAG)
- Ollama (llama3 + embeddings)
- React frontend

## Architecture
- chat-service → orchestrator
- rag-service → document retrieval
- llm-service → LLM inference

## How it works

1. User sends question
2. Intent is detected
3. Relevant docs are retrieved (RAG)
4. LLM answers using context
5. If no context → fallback to LLM


ollama run llma3

react starts

**npm start

http://localhost:3000**