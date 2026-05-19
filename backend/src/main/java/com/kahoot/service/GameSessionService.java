package com.kahoot.service;

import com.kahoot.model.Game;
import com.kahoot.model.GameSession;
import com.kahoot.model.Question;
import com.kahoot.repository.AnswerRepository;
import com.kahoot.repository.GameRepository;
import com.kahoot.repository.GameSessionRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GameSessionService {

    private final GameSessionRepository gameSessionRepository;
    private final GameRepository gameRepository;
    private final AnswerRepository answerRepository;

    public GameSessionService(GameSessionRepository gameSessionRepository,
                              GameRepository gameRepository,
                              AnswerRepository answerRepository) {
        this.gameSessionRepository = gameSessionRepository;
        this.gameRepository = gameRepository;
        this.answerRepository = answerRepository;
    }

    public GameSession createSession(String gameId, String groupId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found: " + gameId));
        if (game.getQuestions().isEmpty()) {
            throw new RuntimeException("Game has no questions");
        }
        GameSession session = new GameSession(gameId, groupId);
        return gameSessionRepository.save(session);
    }

    public Optional<GameSession> getSessionById(String id) {
        return gameSessionRepository.findById(id);
    }

    public Optional<Question> getCurrentQuestion(String sessionId) {
        GameSession session = gameSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));
        Game game = gameRepository.findById(session.getGameId())
                .orElseThrow(() -> new RuntimeException("Game not found"));
        List<Question> questions = game.getQuestions();
        if (session.getCurrentQuestionIndex() >= questions.size()) {
            return Optional.empty();
        }
        return Optional.of(questions.get(session.getCurrentQuestionIndex()));
    }

    public GameSession nextQuestion(String sessionId) {
        GameSession session = gameSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));
        Game game = gameRepository.findById(session.getGameId())
                .orElseThrow(() -> new RuntimeException("Game not found"));
        int nextIndex = session.getCurrentQuestionIndex() + 1;
        if (nextIndex >= game.getQuestions().size()) {
            session.setStatus(GameSession.Status.COMPLETED);
        }
        session.setCurrentQuestionIndex(nextIndex);
        return gameSessionRepository.save(session);
    }

    public List<Map<String, Object>> getScores(String sessionId) {
        GameSession session = gameSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));
        Game game = gameRepository.findById(session.getGameId())
                .orElseThrow(() -> new RuntimeException("Game not found"));

        var allAnswers = answerRepository.findBySessionId(sessionId);
        int totalQuestions = game.getQuestions().size();

        Map<String, Integer> scoreMap = new HashMap<>();
        Map<String, Long> answeredMap = new HashMap<>();

        for (var answer : allAnswers) {
            if (answer.isCorrect()) {
                scoreMap.merge(answer.getPlayerName(), 1, Integer::sum);
            }
            answeredMap.merge(answer.getPlayerName(), 1L, Long::sum);
        }

        return scoreMap.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("playerName", entry.getKey());
                    item.put("score", entry.getValue());
                    item.put("totalQuestions", totalQuestions);
                    item.put("answeredCount", answeredMap.getOrDefault(entry.getKey(), 0L));
                    return item;
                })
                .sorted((a, b) -> Integer.compare((int) b.get("score"), (int) a.get("score")))
                .collect(Collectors.toList());
    }
}
