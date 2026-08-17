package com.example.meeting_notes_copilot.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "meeting-notes.storage")
public record MeetingStorageProperties(
		String baseDir
) {
}

