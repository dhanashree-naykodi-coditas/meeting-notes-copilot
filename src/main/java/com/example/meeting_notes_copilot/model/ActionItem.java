package com.example.meeting_notes_copilot.model;

import jakarta.validation.constraints.NotBlank;

public record ActionItem(
		@NotBlank String owner,
		@NotBlank String task,
		String dueDate
) {
}

