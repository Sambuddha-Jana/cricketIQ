
package com.cricketiq.service;

import com.cricketiq.entity.Player;
import com.cricketiq.repository.PlayerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    // Add player
    public Player addPlayer(Player player) {
        return playerRepository.save(player);
    }

    // Get all players
    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    // Get player by ID
    public Player getPlayerById(Long id) {
        return playerRepository.findById(id).orElse(null);
    }

    // Update player
    public Player updatePlayer(Long id, Player updatedPlayer) {

        Player player = playerRepository.findById(id).orElse(null);

        if (player != null) {

            player.setName(updatedPlayer.getName());
            player.setCountry(updatedPlayer.getCountry());
            player.setRole(updatedPlayer.getRole());

            return playerRepository.save(player);
        }

        return null;
    }

    // Delete player
    public void deletePlayer(Long id) {
        playerRepository.deleteById(id);
    }
}
