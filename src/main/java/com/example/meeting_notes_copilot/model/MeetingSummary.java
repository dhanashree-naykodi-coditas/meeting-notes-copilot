package com.example.meeting_notes_copilot.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record MeetingSummary(
		@NotBlank String shortSummary,
		@NotNull @Valid List<ActionItem> actionItems
) {
}

