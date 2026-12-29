package com.example.springai_demo.service;

import com.example.springai_demo.advisor.TokenUsageAdvisor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.VectorStoreChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RAGService {
    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final ChatMemory chatMemory;

    @Value("classpath:notes.pdf")
    Resource pdfFile;

    public void ingestPdfToVectorStore() {
        PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfFile);
        List<Document> pages = reader.get();

        TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
                .withChunkSize(200)
                .build();

        List<Document> chunks = tokenTextSplitter.apply(pages);
        vectorStore.add(chunks);
    }

    public String askAIWithAdvisors(String prompt, String userId) {
        return chatClient.prompt()
                .system("""
                        You are an AI assistant called Cody.
                            Answer in a friendly, conversational tone.
                            Answer factual questions ONLY from the document context provided.
                            If the context doesn't contain the answer, say "I couldn't find that in your notes."
                            Do not use your own knowledge or earlier answers for facts.
                    """)
                .user(prompt)
                .advisors(a -> a
                        .advisors(
                                SafeGuardAdvisor.builder()
                                        .sensitiveWords(List.of("Politics", "politics", "election", "Election"))
                                        .failureResponse("Sorry, I can't discuss that topic.")
                                        .order(Ordered.HIGHEST_PRECEDENCE)
                                        .build(),

                                MessageChatMemoryAdvisor.builder(chatMemory)
                                        .build(),
                                VectorStoreChatMemoryAdvisor.builder(vectorStore)
                                .defaultTopK(5)
                                .build(),
                                QuestionAnswerAdvisor.builder(vectorStore)
                                        .searchRequest(SearchRequest.builder()
                                                .filterExpression("file_name == 'notes.pdf'")
                                                .topK(4)
                                                .build())
                                        .build(),
                        new TokenUsageAdvisor())
                        .param(ChatMemory.CONVERSATION_ID, userId))
                .call()
                .content();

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
                .similarityThreshold(0.7)
                .filterExpression("file_name == 'notes.pdf'")
                .build());

        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        PromptTemplate promptTemplate = new PromptTemplate(template);
        String systemPrompt = promptTemplate.render(Map.of("context", context));


        return chatClient.prompt()
                .system(systemPrompt)
                .advisors()
                .user(prompt)
                .call()
                .content();
    }
}
