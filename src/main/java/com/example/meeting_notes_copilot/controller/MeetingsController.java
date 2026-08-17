package com.example.meeting_notes_copilot.controller;

import com.example.meeting_notes_copilot.model.MeetingRecord;
import com.example.meeting_notes_copilot.model.MeetingSummary;
import com.example.meeting_notes_copilot.service.ActionItemsExportService;
import com.example.meeting_notes_copilot.service.IndexingService;
import com.example.meeting_notes_copilot.service.SummarizerService;
import com.example.meeting_notes_copilot.service.TranscriptionService;
import com.example.meeting_notes_copilot.storage.MeetingStore;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/meetings")
public class MeetingsController {

	private final TranscriptionService transcriptionService;
	private final SummarizerService summarizerService;
	private final IndexingService indexingService;
	private final MeetingStore meetingStore;
	private final ObjectProvider<ActionItemsExportService> actionItemsExportService;

	public MeetingsController(
			TranscriptionService transcriptionService,
			SummarizerService summarizerService,
			IndexingService indexingService,
			MeetingStore meetingStore,
			ObjectProvider<ActionItemsExportService> actionItemsExportService
	) {
		this.transcriptionService = transcriptionService;
		this.summarizerService = summarizerService;
		this.indexingService = indexingService;
		this.meetingStore = meetingStore;
		this.actionItemsExportService = actionItemsExportService;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public CreateMeetingResponse createMeeting(
			@RequestParam("audioFile") MultipartFile audioFile,
			@RequestParam(value = "title", required = false) String title,
			@RequestParam(value = "recordedAt", required = false) String recordedAt
	) {
		String meetingId = UUID.randomUUID().toString();
		String resolvedTitle = (title == null || title.isBlank()) ? "Meeting " + meetingId.substring(0, 8) : title.trim();
		String resolvedRecordedAt = (recordedAt == null || recordedAt.isBlank())
				? OffsetDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).toString()
				: recordedAt.trim();

		long t0 = System.currentTimeMillis();
		String transcript = transcriptionService.transcribe(audioFile);
		long sttMs = System.currentTimeMillis() - t0;

		long t1 = System.currentTimeMillis();
		MeetingSummary summary = summarizerService.summarize(transcript);
		long llmMs = System.currentTimeMillis() - t1;

		long t2 = System.currentTimeMillis();
		List<MeetingRecord.IndexedChunk> chunks = indexingService.indexMeeting(meetingId, resolvedRecordedAt, transcript);
		long embedMs = System.currentTimeMillis() - t2;

		MeetingRecord record = new MeetingRecord(
				meetingId,
				resolvedTitle,
				resolvedRecordedAt,
				transcript,
				summary,
				Instant.now(),
				chunks
		);
		meetingStore.save(record);

		return new CreateMeetingResponse(
				meetingId,
				resolvedTitle,
				resolvedRecordedAt,
				transcript,
				summary,
				new Timings(sttMs, llmMs, embedMs, System.currentTimeMillis() - t0)
		);
	}

	@PostMapping(path = "/{id}/export-action-items", produces = MediaType.APPLICATION_JSON_VALUE)
	public ExportActionItemsResponse exportActionItems(@PathVariable("id") @NotBlank String id) {
		ActionItemsExportService exporter = actionItemsExportService.getIfAvailable();
		if (exporter == null) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "MCP client is disabled");
		}

		MeetingRecord meeting = meetingStore.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Unknown meetingId: " + id));

		String outputPath = exporter.exportActionItems(meeting);
		return new ExportActionItemsResponse(id, outputPath);
	}

	public record CreateMeetingResponse(
			String meetingId,
			String title,
			String recordedAt,
			String transcript,
			MeetingSummary summary,
			Timings timings
	) {}

	public record Timings(long sttMs, long llmMs, long embedMs, long totalMs) {}

	public record ExportActionItemsResponse(String meetingId, String outputPath) {}
}

