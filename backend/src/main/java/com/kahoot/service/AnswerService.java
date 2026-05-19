package com.kahoot.service;

import com.kahoot.model.Answer;
import com.kahoot.model.Game;
import com.kahoot.model.GameSession;
import com.kahoot.model.Question;
import com.kahoot.repository.AnswerRepository;
import com.kahoot.repository.GameRepository;
import com.kahoot.repository.GameSessionRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final GameSessionRepository gameSessionRepository;
    private final GameRepository gameRepository;

    public AnswerService(AnswerRepository answerRepository,
                         GameSessionRepository gameSessionRepository,
                         GameRepository gameRepository) {
        this.answerRepository = answerRepository;
        this.gameSessionRepository = gameSessionRepository;
        this.gameRepository = gameRepository;
    }

    public Answer submitAnswer(String sessionId, String playerName, int selectedAnswer) {
        GameSession session = gameSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));

        if (session.getStatus() == GameSession.Status.COMPLETED) {
            throw new RuntimeException("Session is already completed");
        }

        Game game = gameRepository.findById(session.getGameId())
                .orElseThrow(() -> new RuntimeException("Game not found"));

        List<Question> questions = game.getQuestions();
        if (session.getCurrentQuestionIndex() >= questions.size()) {
            throw new RuntimeException("No more questions");
        }

        Question currentQuestion = questions.get(session.getCurrentQuestionIndex());

        if (answerRepository.existsBySessionIdAndPlayerNameAndQuestionId(
                sessionId, playerName, currentQuestion.getId())) {
            throw new RuntimeException("Player already answered this question");
        }

        boolean correct = (selectedAnswer == currentQuestion.getCorrectAnswer());
        Answer answer = new Answer(sessionId, playerName, currentQuestion.getId(), selectedAnswer, correct);
        return answerRepository.save(answer);
    }
}
