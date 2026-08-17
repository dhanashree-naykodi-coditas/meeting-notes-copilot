package com.example.meeting_notes_copilot.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PreDestroy;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class VectorStoreConfig {

	private SimpleVectorStore simpleVectorStore;
	private File persistenceFile;

	@Bean
	VectorStore vectorStore(
			EmbeddingModel embeddingModel,
			@Value("${meeting-notes.storage.base-dir:data}") String baseDir
	) {
		this.simpleVectorStore = SimpleVectorStore.builder(embeddingModel).build();
		Path filePath = Path.of(baseDir, "vectorstore.json");
		this.persistenceFile = filePath.toFile();

		try {
			Files.createDirectories(filePath.getParent());
		}
		catch (Exception e) {
			throw new RuntimeException("Failed to create storage directory", e);
		}

		if (persistenceFile.exists() && persistenceFile.length() > 0) {
			simpleVectorStore.load(persistenceFile);
		}

		return simpleVectorStore;
	}

	@PreDestroy
	public void saveOnShutdown() {
		if (simpleVectorStore != null && persistenceFile != null) {
			simpleVectorStore.save(persistenceFile);
		}
	}
}

