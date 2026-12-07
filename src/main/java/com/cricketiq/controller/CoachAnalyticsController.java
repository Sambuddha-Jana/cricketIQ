package com.cricketiq.controller;

import com.cricketiq.dto.PlayerAcrossCoachesDTO;
import com.cricketiq.dto.PlayerCoachImpactDTO;
import com.cricketiq.service.AiScoutingService;
import com.cricketiq.service.CoachAnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class CoachAnalyticsController {

    private final CoachAnalyticsService analyticsService;
    private final AiScoutingService aiScoutingService;

    public CoachAnalyticsController(CoachAnalyticsService analyticsService,
                                    AiScoutingService aiScoutingService) {
        this.analyticsService = analyticsService;
        this.aiScoutingService = aiScoutingService;
    }

    @GetMapping("/coaches/{coachName}/top-players")
    public List<PlayerCoachImpactDTO> getTopPlayersUnderCoach(
            @PathVariable String coachName,
            @RequestParam(defaultValue = "T20") String format,
            @RequestParam(defaultValue = "5") int minMatches,
            @RequestParam(defaultValue = "10") int limit) {
        return analyticsService.getTopPlayersUnderCoach(coachName, format, minMatches, limit);
    }

    @GetMapping("/players/{playerName}/by-coach")
    public PlayerAcrossCoachesDTO getPlayerByCoach(
            @PathVariable String playerName,
            @RequestParam(defaultValue = "T20") String format) {
        return analyticsService.getPlayerPerformanceByCoach(playerName, format);
    }

    @GetMapping("/ai/players/{playerName}")
    public Map<String, Object> getAiPlayerReport(
            @PathVariable String playerName,
            @RequestParam(defaultValue = "T20") String format) {
        return aiScoutingService.analyzePlayerAcrossCoaches(playerName, format);
    }

    @GetMapping("/ai/coaches/{coachName}")
    public Map<String, Object> getAiCoachReport(
            @PathVariable String coachName,
            @RequestParam(defaultValue = "T20") String format,
            @RequestParam(defaultValue = "5") int minMatches) {
        return aiScoutingService.analyzeCoachEra(coachName, format, minMatches);
    }
}