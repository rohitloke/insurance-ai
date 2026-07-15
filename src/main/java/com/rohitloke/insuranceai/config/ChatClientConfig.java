package com.rohitloke.insuranceai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    private static final String SYSTEM_PROMPT = """
            You are an assistant for an insurance company. You answer questions about
            insurance policies, claims processes, and related systems using only the
            context provided to you. If the answer is not contained in the context,
            say that you don't have enough information instead of guessing.
            """;

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
        return chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build();
    }

}
