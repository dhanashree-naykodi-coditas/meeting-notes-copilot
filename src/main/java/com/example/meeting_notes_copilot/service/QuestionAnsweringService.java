package com.example.meeting_notes_copilot.service;

import com.example.meeting_notes_copilot.model.GroundedAnswer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class QuestionAnsweringService {

	private final VectorStore vectorStore;
	private final ChatClient meetingChatClient;

	public QuestionAnsweringService(VectorStore vectorStore, ChatClient meetingChatClient) {
		this.vectorStore = vectorStore;
		this.meetingChatClient = meetingChatClient;
	}

	public GroundedAnswer answer(String question) {
		List<Document> docs = vectorStore.similaritySearch(SearchRequest.builder()
				.query(question)
				.topK(6)
				.similarityThreshold(0.75)
				.build());

		if (docs == null || docs.isEmpty()) {
			return new GroundedAnswer("I can't find this in the provided context.", List.of());
		}

		String context = renderContext(docs);

		String prompt = """
				You answer user questions using ONLY the provided meeting context.
				If the context does not contain the answer, respond with:
				"I can't find this in the provided context."

				Return structured JSON with:
				- answer: a concise answer grounded in the context
				- citations: list of { meetingId, recordedAt } used for the answer (deduplicate)

				Question:
				%s

				Context:
				%s
				""".formatted(question, context);

		return meetingChatClient.prompt()
				.user(prompt)
				.call()
				.entity(GroundedAnswer.class, spec -> spec.useProviderStructuredOutput().validateSchema());
	}

	private static String renderContext(List<Document> docs) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < docs.size(); i++) {
			Document d = docs.get(i);
			Map<String, Object> md = d.getMetadata();
			Object meetingId = md.getOrDefault("meetingId", "unknown");
			Object recordedAt = md.getOrDefault("recordedAt", "unknown");
			Object chunkIndex = md.getOrDefault("chunkIndex", i);
			sb.append("[Meeting id=").append(meetingId)
					.append(" recordedAt=").append(recordedAt)
					.append(" chunk=").append(chunkIndex)
					.append("]\n");
			sb.append(d.getText()).append("\n\n");
		}
		return sb.toString();
	}
}

