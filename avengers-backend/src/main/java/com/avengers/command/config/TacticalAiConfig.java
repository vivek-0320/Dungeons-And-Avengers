package com.avengers.command.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TacticalAiConfig {

    @Bean
    public ChatClient openAIClient(@Qualifier("openAiChatModel") ChatModel openAiChatModel) {
        return ChatClient.builder(openAiChatModel).build();
    }

    @Bean
    public ChatClient ollamaClient(@Qualifier("ollamaChatModel") ChatModel ollamChatModel) {
        return ChatClient.builder(ollamChatModel).build();
    }
}
