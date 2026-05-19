package com.kahoot.controller;

import com.kahoot.model.Game;
import com.kahoot.model.Question;
import com.kahoot.service.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    public ResponseEntity<Game> createGame(@RequestBody Map<String, String> body) {
        String title = body.get("title");
        String description = body.get("description");
        if (title == null || title.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Game game = gameService.createGame(title, description);
        return ResponseEntity.ok(game);
    }

    @GetMapping
    public ResponseEntity<List<Game>> getAllGames() {
        List<Game> games = gameService.getAllGames();
        return ResponseEntity.ok(games);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Game> getGameById(@PathVariable String id) {
        return gameService.getGameById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGame(@PathVariable String id) {
        gameService.deleteGame(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{gameId}/questions")
    public ResponseEntity<Game> addQuestion(@PathVariable String gameId, @RequestBody Question question) {
        if (question.getText() == null || question.getText().isBlank() ||
            question.getOptions() == null || question.getOptions().size() < 2) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Game game = gameService.addQuestion(gameId, question);
            return ResponseEntity.ok(game);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{gameId}/questions/{questionId}")
    public ResponseEntity<Game> removeQuestion(@PathVariable String gameId, @PathVariable String questionId) {
        try {
            Game game = gameService.removeQuestion(gameId, questionId);
            return ResponseEntity.ok(game);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
