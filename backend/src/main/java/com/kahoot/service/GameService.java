package com.kahoot.service;

import com.kahoot.model.Game;
import com.kahoot.model.Question;
import com.kahoot.repository.GameRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public Game createGame(String title, String description) {
        Game game = new Game(title, description);
        return gameRepository.save(game);
    }

    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }

    public Optional<Game> getGameById(String id) {
        return gameRepository.findById(id);
    }

    public void deleteGame(String id) {
        gameRepository.deleteById(id);
    }

    public Game addQuestion(String gameId, Question question) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found: " + gameId));
        game.getQuestions().add(question);
        return gameRepository.save(game);
    }

    public Game removeQuestion(String gameId, String questionId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found: " + gameId));
        game.getQuestions().removeIf(q -> q.getId().equals(questionId));
        return gameRepository.save(game);
    }
}
