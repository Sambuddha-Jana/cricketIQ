package com.cricketiq.service;

import com.cricketiq.dto.PlayerAcrossCoachesDTO;
import com.cricketiq.dto.PlayerCoachImpactDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AiScoutingService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final CoachAnalyticsService analyticsService;
    private final Map<String, Map<String, Object>> reportCache = new ConcurrentHashMap<>();

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    @Value("${gemini.model:gemini-3.5-flash-lite}")
    private String geminiModel;

    public AiScoutingService(RestClient.Builder builder,
                             ObjectMapper objectMapper,
                             CoachAnalyticsService analyticsService) {
        this.restClient = builder.build();
        this.objectMapper = objectMapper;
        this.analyticsService = analyticsService;
    }

    public Map<String, Object> analyzePlayerAcrossCoaches(String playerName, String format) {
        String cacheKey = "PLAYER:" + playerName.trim().toLowerCase() + ":" + format.trim().toUpperCase();
        Map<String, Object> cached = reportCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        PlayerAcrossCoachesDTO stats = analyticsService.getPlayerPerformanceByCoach(playerName, format);
        if (stats.getCoachBreakdowns().isEmpty()) {
            return Map.of(
                    "playerName", playerName,
                    "format", format,
                    "aiReport", "No match data found to analyze."
            );
        }

        try {
            String statsJson = objectMapper.writeValueAsString(stats);
            String prompt = """
                    You are a cricket performance analyst.
                    Using ONLY the JSON below for %s in %s cricket, write a concise 3-part scouting brief (max 180 words):
                    1. Best Coach Era & Verdict
                    2. Tactical & Phase Reasons Why (cite exact averages, strike rates, economies, or phase splits)
                    3. Role Shift Across Coaches
                    Do NOT invent any numbers.

                    Stats JSON:
                    %s
                    """.formatted(stats.getPlayerName(), stats.getFormat(), statsJson);

            String aiText = callGemini(prompt);

            Map<String, Object> result = Map.of(
                    "playerName", stats.getPlayerName(),
                    "format", stats.getFormat(),
                    "bestCoach", stats.getBestCoach(),
                    "aiReport", aiText,
                    "underlyingStats", stats
            );
            reportCache.put(cacheKey, result);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate AI scouting report: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> analyzeCoachEra(String coachName, String format, int minMatches) {
        String cacheKey = "COACH:" + coachName.trim().toLowerCase() + ":" + format.trim().toUpperCase() + ":" + minMatches;
        Map<String, Object> cached = reportCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<PlayerCoachImpactDTO> topPlayers =
                analyticsService.getTopPlayersUnderCoach(coachName, format, minMatches, 5);

        if (topPlayers.isEmpty()) {
            return Map.of("coachName", coachName, "format", format, "aiReport", "No data found for this coach.");
        }

        try {
            String statsJson = objectMapper.writeValueAsString(topPlayers);
            String prompt = """
                    You are a cricket strategist.
                    Using ONLY the top 5 performers JSON below under coach %s in %s cricket, write a concise brief (max 200 words):
                    1. Tactical identity of %s's tenure.
                    2. Why the top players thrived (cite exact phase stats and deltas).
                    Do NOT invent any numbers.

                    Top Performers JSON:
                    %s
                    """.formatted(coachName, format, coachName, statsJson);

            String aiText = callGemini(prompt);

            Map<String, Object> result = Map.of(
                    "coachName", coachName,
                    "format", format,
                    "aiReport", aiText,
                    "topPlayers", topPlayers
            );
            reportCache.put(cacheKey, result);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate coach AI report: " + e.getMessage(), e);
        }
    }

    private String callGemini(String prompt) {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY is not configured.");
        }

        Set<String> modelsToTry = new LinkedHashSet<>(List.of(
                geminiModel,
                "gemini-3.5-flash-lite",
                "gemini-3.8-flash"
        ));

        RuntimeException lastError = null;

        for (String model : modelsToTry) {
            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", prompt)))
                    ),
                    "generationConfig", Map.of("temperature", 0.3)
            );

            String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                    + model + ":generateContent";

            try {
                JsonNode response = restClient.post()
                        .uri(url)
                        .header("x-goog-api-key", geminiApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(requestBody)
                        .retrieve()
                        .body(JsonNode.class);

                if (response != null) {
                    return response.path("candidates")
                            .path(0)
                            .path("content")
                            .path("parts")
                            .path(0)
                            .path("text")
                            .asString("No analysis generated.");
                }
            } catch (HttpStatusCodeException e) {
                int code = e.getStatusCode().value();
                if (code == 503 || code == 429 || code == 404) {
                    System.out.println("Model " + model + " returned " + code + ", trying fallback...");
                    lastError = e;
                    continue;
                }
                throw e;
            }
        }

        throw new RuntimeException("All Gemini models are currently unavailable. Please retry in a moment.", lastError);
    }
}