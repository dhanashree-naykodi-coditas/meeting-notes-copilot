package com.example.meeting_notes_copilot.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record GroundedAnswer(
		@NotBlank String answer,
		@NotNull @Valid List<Citation> citations
) {
}

