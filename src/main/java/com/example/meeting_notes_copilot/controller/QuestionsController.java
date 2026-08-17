package com.example.meeting_notes_copilot.controller;

import com.example.meeting_notes_copilot.model.GroundedAnswer;
import com.example.meeting_notes_copilot.service.QuestionAnsweringService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/questions")
public class QuestionsController {

	private final QuestionAnsweringService questionAnsweringService;

	public QuestionsController(QuestionAnsweringService questionAnsweringService) {
		this.questionAnsweringService = questionAnsweringService;
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public GroundedAnswer ask(@RequestBody AskRequest req) {
		return questionAnsweringService.answer(req.question());
	}

	public record AskRequest(@NotBlank String question) {}
}

