package com.example.meeting_notes_copilot.service;

import com.example.meeting_notes_copilot.model.MeetingSummary;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class SummarizerService {

	private final ChatClient meetingChatClient;

	public SummarizerService(ChatClient meetingChatClient) {
		this.meetingChatClient = meetingChatClient;
	}

	public MeetingSummary summarize(String transcript) {
		String prompt = """
				Summarize this meeting transcript as structured JSON.

				Requirements:
				- shortSummary: 1-3 sentences.
				- actionItems: a list of action items.
				  - Each action item must include: owner, task, dueDate (string or null).
				  - If owner is unclear, set owner to "Unassigned".
				  - If no due date is mentioned, set dueDate to null.

				Transcript:
				%s
				""".formatted(transcript);

		return meetingChatClient.prompt()
				.user(prompt)
				.call()
				.entity(MeetingSummary.class, spec -> spec.useProviderStructuredOutput().validateSchema());
	}
}

