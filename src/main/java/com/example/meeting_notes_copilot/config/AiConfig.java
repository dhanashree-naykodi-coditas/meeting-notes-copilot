package com.example.meeting_notes_copilot.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

	@Bean
	ChatClient meetingChatClient(ChatClient.Builder builder) {
		return builder.defaultSystem("""
				You are a meeting-notes copilot.

				When asked to produce structured output, respond with valid JSON only.
				Do not wrap JSON in markdown fences.
				""").build();
	}
}

