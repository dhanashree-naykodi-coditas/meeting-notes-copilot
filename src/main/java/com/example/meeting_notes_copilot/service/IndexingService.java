package com.example.meeting_notes_copilot.service;

import com.example.meeting_notes_copilot.model.MeetingRecord;
import com.example.meeting_notes_copilot.util.Chunker;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class IndexingService {

	private final VectorStore vectorStore;

	public IndexingService(VectorStore vectorStore) {
		this.vectorStore = vectorStore;
	}

	public List<MeetingRecord.IndexedChunk> indexMeeting(String meetingId, String recordedAt, String transcript) {
		List<String> chunks = Chunker.chunkByChars(transcript, 1200, 200);
		List<Document> documents = new ArrayList<>(chunks.size());
		List<MeetingRecord.IndexedChunk> indexed = new ArrayList<>(chunks.size());

		for (int i = 0; i < chunks.size(); i++) {
			String chunkId = meetingId + "-" + i;
			String text = chunks.get(i);
			Map<String, Object> metadata = new HashMap<>();
			metadata.put("meetingId", meetingId);
			metadata.put("recordedAt", recordedAt);
			metadata.put("chunkIndex", i);

			Document doc = new Document(chunkId, text, metadata);
			documents.add(doc);
			indexed.add(new MeetingRecord.IndexedChunk(chunkId, text, i));
		}

		if (!documents.isEmpty()) {
			vectorStore.add(documents);
		}

		return indexed;
	}
}

