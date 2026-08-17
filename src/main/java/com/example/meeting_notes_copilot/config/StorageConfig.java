package com.example.meeting_notes_copilot.config;

import com.example.meeting_notes_copilot.storage.MeetingStorageProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MeetingStorageProperties.class)
public class StorageConfig {
}

