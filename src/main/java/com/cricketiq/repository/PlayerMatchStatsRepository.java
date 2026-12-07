package com.cricketiq.repository;

import com.cricketiq.entity.PlayerMatchStats;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerMatchStatsRepository extends JpaRepository<PlayerMatchStats, Long> {

    List<PlayerMatchStats> findByCoachNameIgnoreCaseAndFormatIgnoreCase(String coachName, String format);

    List<PlayerMatchStats> findByPlayerNameIgnoreCase(String playerName);

    List<PlayerMatchStats> findByPlayerNameIgnoreCaseAndFormatIgnoreCase(String playerName, String format);

    List<PlayerMatchStats> findByPlayerNameContainingIgnoreCaseAndFormatIgnoreCase(String playerName, String format);

    List<PlayerMatchStats> findByFormatIgnoreCase(String format);
}