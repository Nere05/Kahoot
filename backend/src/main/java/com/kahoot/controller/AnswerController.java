package com.kahoot.controller;

import com.kahoot.model.Answer;
import com.kahoot.service.AnswerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sessions/{sessionId}/answers")
public class AnswerController {

    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @PostMapping
    public ResponseEntity<?> submitAnswer(@PathVariable String sessionId,
                                           @RequestBody Map<String, Object> body) {
        String playerName = (String) body.get("playerName");
        int selectedAnswer = (int) body.get("selectedAnswer");
        if (playerName == null || playerName.isBlank()) {
            return ResponseEntity.badRequest().body("playerName is required");
        }
        try {
            Answer answer = answerService.submitAnswer(sessionId, playerName, selectedAnswer);
            return ResponseEntity.ok(answer);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
