package com.kahoot.controller;

import com.kahoot.model.GameSession;
import com.kahoot.model.Question;
import com.kahoot.service.GameSessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
public class GameSessionController {

    private final GameSessionService gameSessionService;

    public GameSessionController(GameSessionService gameSessionService) {
        this.gameSessionService = gameSessionService;
    }

    @PostMapping
    public ResponseEntity<?> createSession(@RequestBody Map<String, String> body) {
        String gameId = body.get("gameId");
        String groupId = body.get("groupId");
        if (gameId == null || groupId == null) {
            return ResponseEntity.badRequest().body("gameId and groupId are required");
        }
        try {
            GameSession session = gameSessionService.createSession(gameId, groupId);
            return ResponseEntity.ok(session);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<GameSession> getSession(@PathVariable String id) {
        return gameSessionService.getSessionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/current-question")
    public ResponseEntity<?> getCurrentQuestion(@PathVariable String id) {
        return gameSessionService.getCurrentQuestion(id)
                .map(q -> {
                    Question publicQ = new Question();
                    publicQ.setId(q.getId());
                    publicQ.setText(q.getText());
                    publicQ.setOptions(q.getOptions());
                    return ResponseEntity.ok().body((Object) publicQ);
                })
                .orElse(ResponseEntity.ok().body(Map.of("message", "No more questions", "finished", true)));
    }

    @PostMapping("/{id}/next")
    public ResponseEntity<GameSession> nextQuestion(@PathVariable String id) {
        try {
            GameSession session = gameSessionService.nextQuestion(id);
            return ResponseEntity.ok(session);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/scores")
    public ResponseEntity<List<Map<String, Object>>> getScores(@PathVariable String id) {
        List<Map<String, Object>> scores = gameSessionService.getScores(id);
        return ResponseEntity.ok(scores);
    }
}
