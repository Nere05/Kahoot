package com.kahoot.repository;

import com.kahoot.model.Answer;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends MongoRepository<Answer, String> {
    List<Answer> findBySessionId(String sessionId);
    List<Answer> findBySessionIdAndPlayerName(String sessionId, String playerName);
    List<Answer> findBySessionIdAndQuestionId(String sessionId, String questionId);
    boolean existsBySessionIdAndPlayerNameAndQuestionId(String sessionId, String playerName, String questionId);
}
