package com.example.springai_demo.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RAGServiceTest {

    @Autowired
    private RAGService ragService;

    @Test
    public void testIngestPdf() {
        ragService.ingestPdfToVectorStore();
    }

    @Test
    public void testAskAI() {
        var response = ragService.askAI("What is RAG ?");
        System.out.println(response);
    }

    @Test
    public void testAskAIWithAdvisor() {
        var response = ragService.askAIWithAdvisors("what it takes to become Chartered Accountant ?", "prakhar123");
        System.out.println(response);
    }
}
