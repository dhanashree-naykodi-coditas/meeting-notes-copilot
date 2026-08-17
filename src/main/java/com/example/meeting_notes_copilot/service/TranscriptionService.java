package com.example.meeting_notes_copilot.service;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class TranscriptionService {

	private final TranscriptionModel transcriptionModel;

	public TranscriptionService(TranscriptionModel transcriptionModel) {
		this.transcriptionModel = transcriptionModel;
	}

	public String transcribe(MultipartFile audioFile) {
		Path tempFile = null;
		try {
			String original = audioFile.getOriginalFilename();
			String suffix = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf('.')) : ".audio";
			tempFile = Files.createTempFile("meeting-audio-" + UUID.randomUUID(), suffix);
			audioFile.transferTo(tempFile);

			AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(new FileSystemResource(tempFile.toFile()));
			AudioTranscriptionResponse response = transcriptionModel.call(prompt);
			return response.getResult().getOutput();
		}
		catch (IOException e) {
			throw new RuntimeException("Failed to transcribe audio", e);
		}
		finally {
			if (tempFile != null) {
				try {
					Files.deleteIfExists(tempFile);
				}
				catch (IOException ignored) {
				}
			}
		}
	}
}

