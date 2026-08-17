package com.example.meeting_notes_copilot.service;

import com.example.meeting_notes_copilot.model.MeetingRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnProperty(prefix = "spring.ai.mcp.client", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ActionItemsExportService {

	private static final Logger log = LoggerFactory.getLogger(ActionItemsExportService.class);

	private final ChatModel chatModel;
	private final ToolCallbackProvider toolCallbackProvider;
	private final ToolCallingManager toolCallingManager;

	public ActionItemsExportService(
			ChatModel chatModel,
			ToolCallbackProvider toolCallbackProvider
	) {
		this.chatModel = chatModel;
		this.toolCallbackProvider = toolCallbackProvider;
		this.toolCallingManager = ToolCallingManager.builder().build();
	}

	public String exportActionItems(MeetingRecord meeting) {
		ToolCallback[] tools = toolCallbackProvider.getToolCallbacks();

		var chatOptions = ToolCallingChatOptions.builder()
				.toolCallbacks(tools)
				.build();

		String system = """
				You are an assistant that manages meeting action items.

				You MUST use filesystem tools (via MCP) to write files.
				Only write into the allowed directory. Never attempt to read or write outside it.
				Do not output the file contents unless asked.
				""";

		String user = """
				Create a markdown file named action-items-%s.md.

				Use ONLY this meeting summary as the source of truth:
				%s

				The file format must be:
				- Title line: "Action Items — %s (%s)"
				- Then bullet list grouped by Owner
				- Each item: Task + Due date (or "No due date mentioned")

				After writing the file, respond with ONLY the absolute file path you wrote.
				""".formatted(meeting.id(), meeting.summary(), meeting.id(), meeting.recordedAt());

		Prompt prompt = new Prompt(List.of(new SystemMessage(system), new UserMessage(user)), chatOptions);

		int iterations = 0;
		int maxIterations = 5;
		var chatResponse = chatModel.call(prompt);

		while (chatResponse != null && chatResponse.hasToolCalls()) {
			iterations++;
			log.info("MCP tool loop iteration {}", iterations);
			if (iterations > maxIterations) {
				throw new IllegalStateException("Tool loop exceeded max iterations: " + maxIterations);
			}
			ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, chatResponse);
			prompt = new Prompt(result.conversationHistory(), chatOptions);
			chatResponse = chatModel.call(prompt);
		}

		if (chatResponse == null) {
			throw new IllegalStateException("No chat response from agent");
		}
		return chatResponse.getResult().getOutput().getText().trim();
	}
}

