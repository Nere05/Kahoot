package com.kahoot.service;

import com.kahoot.model.PlayerGroup;
import com.kahoot.repository.PlayerGroupRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PlayerGroupService {

    private final PlayerGroupRepository playerGroupRepository;

    public PlayerGroupService(PlayerGroupRepository playerGroupRepository) {
        this.playerGroupRepository = playerGroupRepository;
    }

    public PlayerGroup createGroup(String name, List<String> players) {
        PlayerGroup group = new PlayerGroup(name, players);
        return playerGroupRepository.save(group);
    }

    public List<PlayerGroup> getAllGroups() {
        return playerGroupRepository.findAll();
    }

    public Optional<PlayerGroup> getGroupById(String id) {
        return playerGroupRepository.findById(id);
    }
}
