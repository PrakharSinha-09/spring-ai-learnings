package com.example.springai_demo.service;

import com.example.springai_demo.dto.Joke;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AIService {

    private final ChatClient chatClient;
    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;

    public float[] getEmbedding(String text) {
        return embeddingModel.embed(text);
    }

    public String askAI(String prompt) {

        String template = """
            You are an AI assistant helping a developer.

            Rules:
            - Use ONLY the information provided in the context
            - You MAY rephrase, summarize, and explain in natural language
            - Do NOT introduce new concepts or facts
            - If multiple context sections are relevant, combine them into a single explanation.
            - If the answer is not present, say "I don't know"

            Context:
            {context}
            
                Answer ONLY from Context. If Context does not explicitly answer the question, output exactly: I don't know
                Example:
                Context: Spring AI supports ChatClient.
                Question: What is Redis?
                Answer: I don't know

            Answer in a friendly and conversational tone.
            """;

        List<Document> documents = vectorStore.similaritySearch(SearchRequest.builder()
                .query(prompt)
                .topK(2)
                .similarityThreshold(0.3)
                .filterExpression("topic == 'ai' or topic == 'vectorstore'")
                .build());

        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        PromptTemplate promptTemplate = new PromptTemplate(template);
        String systemPrompt = promptTemplate.render(Map.of("context", context));


        return chatClient.prompt()
                .system(systemPrompt)
                .advisors(new SimpleLoggerAdvisor())
                .user(prompt)
                .call()
                .content();
    }

    public void ingestDataToVectorDB(String text) {
        Document document = new Document(text);
        vectorStore.add(List.of(document));
        vectorStore.add(springAiDocs());
    }

    public List<Document> similaritySearch(String text) {
        return vectorStore.similaritySearch(SearchRequest.builder()
                        .query(text)
                        .topK(3)
                        .similarityThreshold(0.3)
                .build());
    }

    public String getJoke(String topic) {

        String systemPrompt = """
            You are an intellectual person, who does onlu serious talking and nothing else.
            if anything comes to you non serious, then just say, I'm an intellect.. I don't pay attention over these
            """;

        PromptTemplate promptTemplate = new PromptTemplate(systemPrompt);
        String renderedText = promptTemplate.render(Map.of("topic", topic));

        var response = chatClient.prompt()
                .user(renderedText)
                .advisors(new SimpleLoggerAdvisor())
                .call()
                .entity(Joke.class);

        return response.text();
    }

    public static List<Document> springAiDocs() {
        return List.of(
                new Document(
                        "Spring AI provides abstractions like ChatClient, ChatModel, and EmbeddingModel to interact with LLMs.",
                        Map.of("topic", "ai")
                ),
                new Document(
                        "A VectorStore is used to persist embeddings and perform similarity search for retrieval augmented generation.",
                        Map.of("topic", "vectorstore")
                ),
                new Document(
                        "Retrieval Augmented Generation combines vector similarity search with prompt augmentation to reduce hallucinations.",
                        Map.of("topic", "vectorstore")
                ),
                new Document(
                        "PgVectorStore stores embeddings inside PostgreSQL using the pgvector extension.",
                        Map.of("topic", "vectorstore")
                ),
                new Document(
                        "ChatClient provides a fluent API to send prompts to language models like OpenAI or Ollama.",
                        Map.of("topic", "ai")
                )
        );
    }
}
