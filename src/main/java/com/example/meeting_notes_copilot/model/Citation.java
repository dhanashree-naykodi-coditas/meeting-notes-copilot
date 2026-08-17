package com.example.meeting_notes_copilot.model;

import jakarta.validation.constraints.NotBlank;

public record Citation(
		@NotBlank String meetingId,
		@NotBlank String recordedAt
) {
}

