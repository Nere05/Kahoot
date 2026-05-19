package com.kahoot.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "player_groups")
public class PlayerGroup {

    @Id
    private String id;
    private String name;
    private List<String> players;
    private LocalDateTime createdAt;

    public PlayerGroup() {
        this.createdAt = LocalDateTime.now();
    }

    public PlayerGroup(String name, List<String> players) {
        this.name = name;
        this.players = players;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getPlayers() { return players; }
    public void setPlayers(List<String> players) { this.players = players; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
