package com.example.meeting_notes_copilot.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public record MeetingRecord(
		@NotBlank String id,
		@NotBlank String title,
		@NotBlank String recordedAt,
		@NotBlank String transcript,
		@NotNull @Valid MeetingSummary summary,
		@NotNull Instant createdAt,
		@NotNull @Valid List<IndexedChunk> chunks
) {
	public record IndexedChunk(
			@NotBlank String chunkId,
			@NotBlank String text,
			int chunkIndex
	) {
	}
}

