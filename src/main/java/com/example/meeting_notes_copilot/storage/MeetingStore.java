package com.example.meeting_notes_copilot.storage;

import com.example.meeting_notes_copilot.model.MeetingRecord;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@Component
public class MeetingStore {

	private final ObjectMapper objectMapper;
	private final Path meetingsDir;

	public MeetingStore(ObjectMapper objectMapper, MeetingStorageProperties props) {
		this.objectMapper = objectMapper;
		this.meetingsDir = Path.of(Optional.ofNullable(props.baseDir()).orElse("data"), "meetings");
	}

	public void save(MeetingRecord record) {
		try {
			Files.createDirectories(meetingsDir);
			Path target = meetingsDir.resolve(record.id() + ".json");
			objectMapper.writerWithDefaultPrettyPrinter().writeValue(target.toFile(), record);
		}
		catch (IOException e) {
			throw new RuntimeException("Failed to save meeting record", e);
		}
	}

	public Optional<MeetingRecord> findById(String id) {
		Path path = meetingsDir.resolve(id + ".json");
		if (!Files.exists(path)) {
			return Optional.empty();
		}
		try {
			return Optional.of(objectMapper.readValue(path.toFile(), MeetingRecord.class));
		}
		catch (Exception e) {
			throw new RuntimeException("Failed to read meeting record " + id, e);
		}
	}
}

