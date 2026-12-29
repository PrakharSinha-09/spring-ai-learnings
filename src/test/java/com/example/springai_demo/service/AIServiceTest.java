package com.example.springai_demo.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.TimeZone;

@SpringBootTest
public class AIServiceTest {

//    static {
//        TimeZone.setDefault(
//                TimeZone.getTimeZone("Asia/Kolkata")
//        );
//    }

    @Autowired
    private AIService aiService;

    @Test
    public void testAskAI() {
        var response = aiService.askAI("What is Apple ?");
        System.out.println(response);
    }

    @Test
    public void testGetJoke() {
        var joke = aiService.getJoke("programmer");
        System.out.println(joke);
    }

    @Test
    public void testEmbedText() {
        var embed = aiService.getEmbedding("embedding testing");
        System.out.println(embed.length);
        for (float e : embed) {
            System.out.println(e+ " ");
        }
    }

    @Test
    public void testingestDataToVectorDB() {
        aiService.ingestDataToVectorDB("example string to test embedding getting stored");
    }

    @Test
    public void testsimilaritySearch() {
        var response = aiService.similaritySearch("The Avengers");
        System.out.println(response);
    }
}
