package com.example.meeting_notes_copilot.util;

import java.util.ArrayList;
import java.util.List;

public final class Chunker {

	private Chunker() {}

	public static List<String> chunkByChars(String text, int chunkSize, int overlap) {
		if (text == null || text.isBlank()) {
			return List.of();
		}
		if (chunkSize <= 0) {
			throw new IllegalArgumentException("chunkSize must be > 0");
		}
		if (overlap < 0 || overlap >= chunkSize) {
			throw new IllegalArgumentException("overlap must be >= 0 and < chunkSize");
		}

		String normalized = text.replace("\r\n", "\n");
		List<String> chunks = new ArrayList<>();
		int start = 0;
		while (start < normalized.length()) {
			int end = Math.min(normalized.length(), start + chunkSize);
			String chunk = normalized.substring(start, end).trim();
			if (!chunk.isEmpty()) {
				chunks.add(chunk);
			}
			if (end == normalized.length()) {
				break;
			}
			start = Math.max(0, end - overlap);
		}
		return chunks;
	}
}

