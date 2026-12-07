package com.cricketiq.service;

import com.cricketiq.dto.IngestionSummaryDTO;
import com.cricketiq.entity.CoachTenure;
import com.cricketiq.entity.MatchRecord;
import com.cricketiq.entity.PlayerMatchStats;
import com.cricketiq.repository.CoachTenureRepository;
import com.cricketiq.repository.MatchRecordRepository;
import com.cricketiq.repository.PlayerMatchStatsRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class CricsheetIngestionService {

    private static final Map<String, String> FORMAT_ZIP_URLS = Map.of(
            "T20", "https://cricsheet.org/downloads/t20s_male_json.zip",
            "ODI", "https://cricsheet.org/downloads/odis_male_json.zip",
            "TEST", "https://cricsheet.org/downloads/tests_male_json.zip"
    );

    private static final Set<String> NON_BOWLER_DISMISSALS = Set.of(
            "run out", "retired hurt", "retired out",
            "obstructing the field", "handled the ball", "timed out"
    );

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final MatchRecordRepository matchRecordRepository;
    private final PlayerMatchStatsRepository playerMatchStatsRepository;
    private final CoachTenureRepository coachTenureRepository;

    @Value("${cricsheet.data.dir:./data/cricsheet}")
    private String localDataDir;

    public CricsheetIngestionService(RestClient.Builder restClientBuilder,
                                     ObjectMapper objectMapper,
                                     MatchRecordRepository matchRecordRepository,
                                     PlayerMatchStatsRepository playerMatchStatsRepository,
                                     CoachTenureRepository coachTenureRepository) {
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
        this.matchRecordRepository = matchRecordRepository;
        this.playerMatchStatsRepository = playerMatchStatsRepository;
        this.coachTenureRepository = coachTenureRepository;
    }

    public IngestionSummaryDTO ingestFromRemoteZip(String format, String teamFilter, int limit) {
        String key = format.trim().toUpperCase();
        String zipUrl = FORMAT_ZIP_URLS.get(key);
        if (zipUrl == null) {
            throw new IllegalArgumentException("Unsupported format: " + format + ". Use T20, ODI, or Test.");
        }

        byte[] zipBytes = restClient.get()
                .uri(zipUrl)
                .retrieve()
                .body(byte[].class);

        if (zipBytes == null || zipBytes.length == 0) {
            throw new IllegalStateException("Downloaded empty ZIP archive from " + zipUrl);
        }

        int scanned = 0;
        int imported = 0;
        int skippedDuplicate = 0;
        int filteredOut = 0;
        int errors = 0;

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            for (ZipEntry entry = zis.getNextEntry(); entry != null; entry = zis.getNextEntry()) {
                if (entry.isDirectory() || !entry.getName().endsWith(".json")) {
                    continue;
                }
                if (limit > 0 && imported >= limit) {
                    break;
                }

                scanned++;
                String matchId = extractMatchId(entry.getName());

                if (matchRecordRepository.existsByCricsheetMatchId(matchId)) {
                    skippedDuplicate++;
                    continue;
                }

                try {
                    byte[] jsonBytes = zis.readAllBytes();
                    JsonNode root = objectMapper.readTree(jsonBytes);
                    boolean saved = processMatchJson(matchId, root, teamFilter);
                    if (saved) {
                        imported++;
                    } else {
                        filteredOut++;
                    }
                } catch (Exception e) {
                    errors++;
                    System.err.println("Failed to parse match " + matchId + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading Cricsheet ZIP stream", e);
        }

        return new IngestionSummaryDTO(zipUrl, teamFilter, scanned, imported, skippedDuplicate, filteredOut, errors);
    }

    public IngestionSummaryDTO ingestFromLocalDirectory(String teamFilter, int limit) {
        Path dir = Paths.get(localDataDir);
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            throw new IllegalStateException("Local Cricsheet directory not found: " + dir.toAbsolutePath());
        }

        int scanned = 0;
        int imported = 0;
        int skippedDuplicate = 0;
        int filteredOut = 0;
        int errors = 0;

        try (Stream<Path> paths = Files.list(dir)) {
            List<Path> jsonFiles = paths
                    .filter(p -> p.toString().endsWith(".json"))
                    .toList();

            for (Path file : jsonFiles) {
                if (limit > 0 && imported >= limit) {
                    break;
                }
                scanned++;
                String matchId = extractMatchId(file.getFileName().toString());

                if (matchRecordRepository.existsByCricsheetMatchId(matchId)) {
                    skippedDuplicate++;
                    continue;
                }

                try {
                    JsonNode root = objectMapper.readTree(file.toFile());
                    boolean saved = processMatchJson(matchId, root, teamFilter);
                    if (saved) {
                        imported++;
                    } else {
                        filteredOut++;
                    }
                } catch (Exception e) {
                    errors++;
                    System.err.println("Failed to parse local match " + matchId + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error scanning local Cricsheet directory", e);
        }

        return new IngestionSummaryDTO(dir.toString(), teamFilter, scanned, imported, skippedDuplicate, filteredOut, errors);
    }

    @Transactional
    protected boolean processMatchJson(String matchId, JsonNode root, String teamFilter) {
        JsonNode info = root.path("info");
        JsonNode teamsNode = info.path("teams");
        if (!teamsNode.isArray() || teamsNode.size() < 2) {
            return false;
        }

        String team1 = teamsNode.get(0).asText();
        String team2 = teamsNode.get(1).asText();

        if (teamFilter != null && !teamFilter.isBlank()
                && !team1.equalsIgnoreCase(teamFilter)
                && !team2.equalsIgnoreCase(teamFilter)) {
            return false;
        }

        JsonNode datesNode = info.path("dates");
        if (!datesNode.isArray() || datesNode.isEmpty()) {
            return false;
        }

        LocalDate matchDate = LocalDate.parse(datesNode.get(0).asText());
        String normalizedFormat = normalizeFormat(info.path("match_type").asText("Unknown"));
        String venue = info.path("venue").asText(null);
        String winner = info.path("outcome").path("winner").asText(null);

        JsonNode pomNode = info.path("player_of_match");
        final String playerOfMatch = (pomNode.isArray() && !pomNode.isEmpty())
                ? pomNode.get(0).asText()
                : null;

        MatchRecord matchRecord = new MatchRecord();
        matchRecord.setCricsheetMatchId(matchId);
        matchRecord.setMatchDate(matchDate);
        matchRecord.setFormat(normalizedFormat);
        matchRecord.setVenue(venue);
        matchRecord.setTeam1(team1);
        matchRecord.setTeam2(team2);
        matchRecord.setWinner(winner);
        matchRecord.setPlayerOfMatch(playerOfMatch);
        final MatchRecord savedMatch = matchRecordRepository.save(matchRecord);

        // Initialize PlayerMatchStats for every player in the playing XI
        Map<String, PlayerMatchStats> statsByPlayer = new HashMap<>();
        Map<String, String> coachByTeam = new HashMap<>();
        coachByTeam.put(team1, resolveCoachName(team1, normalizedFormat, matchDate));
        coachByTeam.put(team2, resolveCoachName(team2, normalizedFormat, matchDate));

        JsonNode playersNode = info.path("players");
        if (playersNode.isObject()) {
            for (String team : List.of(team1, team2)) {
                JsonNode squad = playersNode.path(team);
                if (squad.isArray()) {
                    for (JsonNode p : squad) {
                        String playerName = p.asText();
                        statsByPlayer.put(playerName, createInitialStats(
                                matchRecord, playerName, team, normalizedFormat,
                                coachByTeam.get(team), matchDate, winner, playerOfMatch
                        ));
                    }
                }
            }
        }

        // Parse ball-by-ball innings
        JsonNode inningsArray = root.path("innings");
        if (inningsArray.isArray()) {
            for (JsonNode innings : inningsArray) {
                if (innings.path("super_over").asBoolean(false)) {
                    continue;
                }

                String battingTeam = innings.path("team").asText();
                String bowlingTeam = battingTeam.equals(team1) ? team2 : team1;

                JsonNode oversArray = innings.path("overs");
                if (!oversArray.isArray()) {
                    continue;
                }

                for (JsonNode overNode : oversArray) {
                    int overNumber = overNode.path("over").asInt(-1);
                    String phase = classifyPhase(normalizedFormat, overNumber);

                    JsonNode deliveries = overNode.path("deliveries");
                    if (!deliveries.isArray()) {
                        continue;
                    }

                    for (JsonNode delivery : deliveries) {
                        String batterName = delivery.path("batter").asText();
                        String bowlerName = delivery.path("bowler").asText();

                        PlayerMatchStats batterStats = statsByPlayer.computeIfAbsent(batterName, name ->
                                createInitialStats(matchRecord, name, battingTeam, normalizedFormat,
                                        coachByTeam.get(battingTeam), matchDate, winner, playerOfMatch));

                        PlayerMatchStats bowlerStats = statsByPlayer.computeIfAbsent(bowlerName, name ->
                                createInitialStats(matchRecord, name, bowlingTeam, normalizedFormat,
                                        coachByTeam.get(bowlingTeam), matchDate, winner, playerOfMatch));

                        JsonNode runsNode = delivery.path("runs");
                        int batterRuns = runsNode.path("batter").asInt(0);
                        boolean nonBoundary = runsNode.path("non_boundary").asBoolean(false);

                        JsonNode extrasNode = delivery.path("extras");
                        int wides = extrasNode.path("wides").asInt(0);
                        int noballs = extrasNode.path("noballs").asInt(0);

                        boolean isWide = wides > 0;
                        boolean isNoBall = noballs > 0;

                        // Batter updates
                        batterStats.setBatted(true);
                        batterStats.setRunsScored(batterStats.getRunsScored() + batterRuns);
                        if (!isWide) {
                            batterStats.setBallsFaced(batterStats.getBallsFaced() + 1);
                            addBattingPhase(batterStats, phase, batterRuns, 1);
                        } else if (batterRuns > 0) {
                            addBattingPhase(batterStats, phase, batterRuns, 0);
                        }

                        if (!nonBoundary) {
                            if (batterRuns == 4) {
                                batterStats.setFours(batterStats.getFours() + 1);
                            } else if (batterRuns == 6) {
                                batterStats.setSixes(batterStats.getSixes() + 1);
                            }
                        }

                        // Bowler updates
                        bowlerStats.setBowled(true);
                        int bowlerRunsConceded = batterRuns + wides + noballs;
                        bowlerStats.setRunsConceded(bowlerStats.getRunsConceded() + bowlerRunsConceded);

                        if (!isWide && !isNoBall) {
                            bowlerStats.setBallsBowled(bowlerStats.getBallsBowled() + 1);
                            if (bowlerRunsConceded == 0) {
                                bowlerStats.setDotBallsBowled(bowlerStats.getDotBallsBowled() + 1);
                            }
                        }

                        // Wickets updates
                        JsonNode wicketsNode = delivery.path("wickets");
                        if (wicketsNode.isArray()) {
                            for (JsonNode wicket : wicketsNode) {
                                String playerOut = wicket.path("player_out").asText("");
                                String kind = wicket.path("kind").asText("").toLowerCase();

                                PlayerMatchStats dismissedPlayer = statsByPlayer.get(playerOut);
                                if (dismissedPlayer != null) {
                                    dismissedPlayer.setDismissed(true);
                                }

                                if (!NON_BOWLER_DISMISSALS.contains(kind)) {
                                    bowlerStats.setWicketsTaken(bowlerStats.getWicketsTaken() + 1);
                                    addBowlingPhaseWicket(bowlerStats, phase);
                                }
                            }
                        }
                    }
                }
            }
        }

        // Only save stats for the filtered team (or both teams if no filter was passed)
        List<PlayerMatchStats> toSave = new ArrayList<>();
        for (PlayerMatchStats stats : statsByPlayer.values()) {
            if (teamFilter == null || teamFilter.isBlank() || stats.getTeam().equalsIgnoreCase(teamFilter)) {
                toSave.add(stats);
            }
        }

        playerMatchStatsRepository.saveAll(toSave);
        return true;
    }

    private PlayerMatchStats createInitialStats(MatchRecord matchRecord, String playerName, String team,
                                                String format, String coachName, LocalDate matchDate,
                                                String winner, String playerOfMatch) {
        PlayerMatchStats stats = new PlayerMatchStats();
        stats.setMatchRecord(matchRecord);
        stats.setPlayerName(playerName);
        stats.setTeam(team);
        stats.setFormat(format);
        stats.setCoachName(coachName);
        stats.setMatchDate(matchDate);
        stats.setTeamWon(winner != null && winner.equalsIgnoreCase(team));
        stats.setPlayerOfMatch(playerOfMatch != null && playerOfMatch.equalsIgnoreCase(playerName));
        return stats;
    }

    private String resolveCoachName(String team, String format, LocalDate matchDate) {
        List<CoachTenure> matches = coachTenureRepository.findActiveCoaches(team, format, matchDate);
        return matches.isEmpty() ? "Unknown" : matches.get(0).getCoachName();
    }

    private String normalizeFormat(String rawFormat) {
        if ("IT20".equalsIgnoreCase(rawFormat) || "T20".equalsIgnoreCase(rawFormat)) {
            return "T20";
        }
        if ("ODI".equalsIgnoreCase(rawFormat) || "ODM".equalsIgnoreCase(rawFormat)) {
            return "ODI";
        }
        if ("Test".equalsIgnoreCase(rawFormat)) {
            return "Test";
        }
        return rawFormat;
    }

    private String classifyPhase(String format, int overNumber) {
        if ("T20".equalsIgnoreCase(format)) {
            if (overNumber < 6) return "PP";
            if (overNumber < 15) return "MID";
            return "DEATH";
        }
        if ("ODI".equalsIgnoreCase(format)) {
            if (overNumber < 10) return "PP";
            if (overNumber < 40) return "MID";
            return "DEATH";
        }
        return "NONE"; // Test matches do not use limited-overs phases
    }

    private void addBattingPhase(PlayerMatchStats stats, String phase, int runs, int balls) {
        if ("PP".equals(phase)) {
            stats.setPowerplayRuns(stats.getPowerplayRuns() + runs);
            stats.setPowerplayBalls(stats.getPowerplayBalls() + balls);
        } else if ("MID".equals(phase)) {
            stats.setMiddleOversRuns(stats.getMiddleOversRuns() + runs);
            stats.setMiddleOversBalls(stats.getMiddleOversBalls() + balls);
        } else if ("DEATH".equals(phase)) {
            stats.setDeathOversRuns(stats.getDeathOversRuns() + runs);
            stats.setDeathOversBalls(stats.getDeathOversBalls() + balls);
        }
    }

    private void addBowlingPhaseWicket(PlayerMatchStats stats, String phase) {
        if ("PP".equals(phase)) {
            stats.setPowerplayWickets(stats.getPowerplayWickets() + 1);
        } else if ("MID".equals(phase)) {
            stats.setMiddleOversWickets(stats.getMiddleOversWickets() + 1);
        } else if ("DEATH".equals(phase)) {
            stats.setDeathOversWickets(stats.getDeathOversWickets() + 1);
        }
    }

    private String extractMatchId(String fileName) {
        int slash = fileName.lastIndexOf('/');
        String base = (slash >= 0) ? fileName.substring(slash + 1) : fileName;
        return base.endsWith(".json") ? base.substring(0, base.length() - 5) : base;
    }
}