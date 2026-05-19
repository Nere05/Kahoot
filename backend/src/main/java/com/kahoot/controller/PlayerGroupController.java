package com.kahoot.controller;

import com.kahoot.model.PlayerGroup;
import com.kahoot.service.PlayerGroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
public class PlayerGroupController {

    private final PlayerGroupService playerGroupService;

    public PlayerGroupController(PlayerGroupService playerGroupService) {
        this.playerGroupService = playerGroupService;
    }

    @PostMapping
    public ResponseEntity<PlayerGroup> createGroup(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        @SuppressWarnings("unchecked")
        List<String> players = (List<String>) body.get("players");
        if (name == null || name.isBlank() || players == null || players.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        PlayerGroup group = playerGroupService.createGroup(name, players);
        return ResponseEntity.ok(group);
    }

    @GetMapping
    public ResponseEntity<List<PlayerGroup>> getAllGroups() {
        List<PlayerGroup> groups = playerGroupService.getAllGroups();
        return ResponseEntity.ok(groups);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlayerGroup> getGroupById(@PathVariable String id) {
        return playerGroupService.getGroupById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
