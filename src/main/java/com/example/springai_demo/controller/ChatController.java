package com.example.springai_demo.controller;

import com.example.springai_demo.tool.FlightBookingTools;
import com.example.springai_demo.tool.TravellingTools;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatClient chatClient;
    private final TravellingTools travellingTools;
    private final FlightBookingTools flightBookingTools;
    private final ChatMemory chatMemory;


    @PostMapping("/chat")
    public String chat(@RequestBody String message, @RequestParam String userId) {
        String systemPrompt = String.format("""
            You are a friendly flight booking assistant.
            Use the available tools to create, view, or update bookings.
            
                When the user asks to book and has given a destination and departure time,
                call create_booking immediately. Do not announce that you will do it.
                Never say a booking was made unless the tool returned a booking ID.
                If the user already confirmed, do not ask again.
            
            IMPORTANT: The current user's ID is "%s".
            When calling tools that require a userId, ALWAYS use this exact value.
            """, userId);

        return  chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .tools(travellingTools, flightBookingTools)
                .advisors(
                        a -> a
                                .advisors(
                                        MessageChatMemoryAdvisor.builder(chatMemory)
                                                .build()
                ).param(ChatMemory.CONVERSATION_ID, userId))
                .call()
                .content();
    }
}
