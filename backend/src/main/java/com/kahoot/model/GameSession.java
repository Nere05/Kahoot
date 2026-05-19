package com.kahoot.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "game_sessions")
public class GameSession {

    public enum Status {
        IN_PROGRESS, COMPLETED
    }

    @Id
    private String id;
    private String gameId;
    private String groupId;
    private int currentQuestionIndex;
    private Status status;
    private LocalDateTime startedAt;

    public GameSession() {
        this.startedAt = LocalDateTime.now();
        this.currentQuestionIndex = 0;
        this.status = Status.IN_PROGRESS;
    }

    public GameSession(String gameId, String groupId) {
        this.gameId = gameId;
        this.groupId = groupId;
        this.currentQuestionIndex = 0;
        this.status = Status.IN_PROGRESS;
        this.startedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getGameId() { return gameId; }
    public void setGameId(String gameId) { this.gameId = gameId; }

    public String getGroupId() { return groupId; }
    public void setGroupId(String groupId) { this.groupId = groupId; }

    public int getCurrentQuestionIndex() { return currentQuestionIndex; }
    public void setCurrentQuestionIndex(int currentQuestionIndex) { this.currentQuestionIndex = currentQuestionIndex; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
}
