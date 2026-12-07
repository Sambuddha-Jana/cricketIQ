package com.cricketiq.service;

import com.cricketiq.dto.PlayerAcrossCoachesDTO;
import com.cricketiq.dto.PlayerCoachImpactDTO;
import com.cricketiq.entity.PlayerMatchStats;
import com.cricketiq.repository.PlayerMatchStatsRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CoachAnalyticsService {

    private final PlayerMatchStatsRepository statsRepository;

    public CoachAnalyticsService(PlayerMatchStatsRepository statsRepository) {
        this.statsRepository = statsRepository;
    }

    public List<PlayerCoachImpactDTO> getTopPlayersUnderCoach(String coachName, String format,
                                                              int minMatches, int limit) {
        List<PlayerMatchStats> allFormatRows = statsRepository.findByFormatIgnoreCase(format);

        Map<String, List<PlayerMatchStats>> underCoach = new HashMap<>();
        Map<String, List<PlayerMatchStats>> underOtherCoaches = new HashMap<>();

        for (PlayerMatchStats row : allFormatRows) {
            if (row.getCoachName().equalsIgnoreCase(coachName)) {
                underCoach.computeIfAbsent(row.getPlayerName(), k -> new ArrayList<>()).add(row);
            } else if (!"Unknown".equalsIgnoreCase(row.getCoachName())) {
                underOtherCoaches.computeIfAbsent(row.getPlayerName(), k -> new ArrayList<>()).add(row);
            }
        }

        List<PlayerCoachImpactDTO> results = new ArrayList<>();
        for (Map.Entry<String, List<PlayerMatchStats>> entry : underCoach.entrySet()) {
            String playerName = entry.getKey();
            List<PlayerMatchStats> coachRows = entry.getValue();

            if (coachRows.size() < minMatches) {
                continue;
            }

            List<PlayerMatchStats> baselineRows = underOtherCoaches.getOrDefault(playerName, Collections.emptyList());
            PlayerCoachImpactDTO dto = buildImpactDTO(playerName, coachName, format, coachRows, baselineRows);
            results.add(dto);
        }

        results.sort((a, b) -> Double.compare(b.getSuccessScore(), a.getSuccessScore()));

        if (limit > 0 && results.size() > limit) {
            return results.subList(0, limit);
        }
        return results;
    }

    public PlayerAcrossCoachesDTO getPlayerPerformanceByCoach(String playerQuery, String format) {
        List<PlayerMatchStats> matchedRows =
                statsRepository.findByPlayerNameContainingIgnoreCaseAndFormatIgnoreCase(playerQuery, format);

        if (matchedRows.isEmpty()) {
            return new PlayerAcrossCoachesDTO(
                    playerQuery, format, "None",
                    "No records found for player matching '" + playerQuery + "' in " + format,
                    Collections.emptyList()
            );
        }

        // If partial query matches multiple players (e.g. "Sharma"), pick the one with the most matches
        Map<String, List<PlayerMatchStats>> rowsByExactPlayer = new HashMap<>();
        for (PlayerMatchStats row : matchedRows) {
            rowsByExactPlayer.computeIfAbsent(row.getPlayerName(), k -> new ArrayList<>()).add(row);
        }

        String primaryPlayer = null;
        List<PlayerMatchStats> playerRows = Collections.emptyList();
        for (Map.Entry<String, List<PlayerMatchStats>> entry : rowsByExactPlayer.entrySet()) {
            if (entry.getValue().size() > playerRows.size()) {
                primaryPlayer = entry.getKey();
                playerRows = entry.getValue();
            }
        }

        Map<String, List<PlayerMatchStats>> rowsByCoach = new HashMap<>();
        for (PlayerMatchStats row : playerRows) {
            rowsByCoach.computeIfAbsent(row.getCoachName(), k -> new ArrayList<>()).add(row);
        }

        List<PlayerCoachImpactDTO> breakdowns = new ArrayList<>();
        for (Map.Entry<String, List<PlayerMatchStats>> entry : rowsByCoach.entrySet()) {
            String coachName = entry.getKey();
            List<PlayerMatchStats> coachRows = entry.getValue();

            List<PlayerMatchStats> otherCoachRows = new ArrayList<>();
            for (PlayerMatchStats row : playerRows) {
                if (!row.getCoachName().equalsIgnoreCase(coachName)
                        && !"Unknown".equalsIgnoreCase(row.getCoachName())) {
                    otherCoachRows.add(row);
                }
            }

            breakdowns.add(buildImpactDTO(primaryPlayer, coachName, format, coachRows, otherCoachRows));
        }

        breakdowns.sort((a, b) -> Double.compare(b.getSuccessScore(), a.getSuccessScore()));

        PlayerCoachImpactDTO top = breakdowns.get(0);
        String verdict = primaryPlayer + " performed best under " + top.getCoachName()
                + " (Success Score: " + top.getSuccessScore() + " across " + top.getMatches() + " matches).";

        return new PlayerAcrossCoachesDTO(primaryPlayer, format, top.getCoachName(), verdict, breakdowns);
    }

    private PlayerCoachImpactDTO buildImpactDTO(String playerName, String coachName, String format,
                                                List<PlayerMatchStats> rows,
                                                List<PlayerMatchStats> baselineRows) {
        PlayerCoachImpactDTO dto = new PlayerCoachImpactDTO();
        dto.setPlayerName(playerName);
        dto.setCoachName(coachName);
        dto.setFormat(format.toUpperCase());

        int matches = rows.size();
        int wins = 0;
        int pom = 0;

        int inningsBatted = 0;
        int runs = 0;
        int ballsFaced = 0;
        int fours = 0;
        int sixes = 0;
        int dismissals = 0;

        int ppRuns = 0, ppBalls = 0;
        int midRuns = 0, midBalls = 0;
        int deathRuns = 0, deathBalls = 0;

        int inningsBowled = 0;
        int ballsBowled = 0;
        int runsConceded = 0;
        int wickets = 0;
        int dotBalls = 0;
        int ppWkts = 0, midWkts = 0, deathWkts = 0;

        for (PlayerMatchStats r : rows) {
            if (r.isTeamWon()) wins++;
            if (r.isPlayerOfMatch()) pom++;

            if (r.isBatted()) {
                inningsBatted++;
                runs += r.getRunsScored();
                ballsFaced += r.getBallsFaced();
                fours += r.getFours();
                sixes += r.getSixes();
                if (r.isDismissed()) dismissals++;

                ppRuns += r.getPowerplayRuns();
                ppBalls += r.getPowerplayBalls();
                midRuns += r.getMiddleOversRuns();
                midBalls += r.getMiddleOversBalls();
                deathRuns += r.getDeathOversRuns();
                deathBalls += r.getDeathOversBalls();
            }

            if (r.isBowled()) {
                inningsBowled++;
                ballsBowled += r.getBallsBowled();
                runsConceded += r.getRunsConceded();
                wickets += r.getWicketsTaken();
                dotBalls += r.getDotBallsBowled();
                ppWkts += r.getPowerplayWickets();
                midWkts += r.getMiddleOversWickets();
                deathWkts += r.getDeathOversWickets();
            }
        }

        double winPct = matches > 0 ? (wins * 100.0) / matches : 0.0;
        double batAvg = dismissals > 0 ? (double) runs / dismissals : runs;
        double sr = ballsFaced > 0 ? (runs * 100.0) / ballsFaced : 0.0;
        double ppSr = ppBalls > 0 ? (ppRuns * 100.0) / ppBalls : 0.0;
        double midSr = midBalls > 0 ? (midRuns * 100.0) / midBalls : 0.0;
        double deathSr = deathBalls > 0 ? (deathRuns * 100.0) / deathBalls : 0.0;
        double boundaryPct = runs > 0 ? ((fours * 4 + sixes * 6) * 100.0) / runs : 0.0;

        double economy = ballsBowled > 0 ? (runsConceded * 6.0) / ballsBowled : 0.0;
        double bowlAvg = wickets > 0 ? (double) runsConceded / wickets : 0.0;
        double dotPct = ballsBowled > 0 ? (dotBalls * 100.0) / ballsBowled : 0.0;

        dto.setMatches(matches);
        dto.setWins(wins);
        dto.setWinPercentage(round2(winPct));
        dto.setPlayerOfMatchAwards(pom);

        dto.setInningsBatted(inningsBatted);
        dto.setTotalRuns(runs);
        dto.setBattingAverage(round2(batAvg));
        dto.setStrikeRate(round2(sr));
        dto.setPowerplayStrikeRate(round2(ppSr));
        dto.setMiddleOversStrikeRate(round2(midSr));
        dto.setDeathOversStrikeRate(round2(deathSr));
        dto.setBoundaryPercentage(round2(boundaryPct));

        dto.setInningsBowled(inningsBowled);
        dto.setTotalWickets(wickets);
        dto.setBowlingEconomy(round2(economy));
        dto.setBowlingAverage(round2(bowlAvg));
        dto.setDotBallPercentage(round2(dotPct));
        dto.setPowerplayWickets(ppWkts);
        dto.setMiddleOversWickets(midWkts);
        dto.setDeathOversWickets(deathWkts);

        // Composite success score (normalized per match + volume/trust weight)
        double battingScore = 0.0;
        if (inningsBatted > 0) {
            double runsPerInnings = (double) runs / inningsBatted;
            battingScore = (runsPerInnings * 1.1) + (sr * 0.22);
        }

        double bowlingScore = 0.0;
        if (inningsBowled > 0 && ballsBowled >= 12) {
            double wicketsPerInnings = (double) wickets / inningsBowled;
            double econBonus = Math.max(0.0, (9.0 - economy) * 5.0);
            double bowlingWorkload = (double) inningsBowled / matches;
            bowlingScore = ((wicketsPerInnings * 24.0) + econBonus) * bowlingWorkload;
        }

        double pomRate = matches > 0 ? ((double) pom / matches) * 40.0 : 0.0;
        double winBonus = winPct * 0.15;
        double trustMultiplier = Math.min(1.0, 0.70 + (matches * 0.02)); // Rewards sustained backing

        double successScore = (battingScore + bowlingScore + pomRate + winBonus) * trustMultiplier;
        dto.setSuccessScore(round2(successScore));

        dto.setWhySuccessful(buildWhyReasons(
                dto, ppBalls, midBalls, deathBalls, ballsBowled, baselineRows
        ));

        return dto;
    }

    private List<String> buildWhyReasons(PlayerCoachImpactDTO dto,
                                         int ppBalls, int midBalls, int deathBalls,
                                         int ballsBowled,
                                         List<PlayerMatchStats> baselineRows) {
        List<String> reasons = new ArrayList<>();

        // 1. Batting tempo & phase dominance
        if (dto.getInningsBatted() >= 3 && dto.getTotalRuns() >= 50) {
            reasons.add("Averaged " + dto.getBattingAverage() + " at a strike rate of " + dto.getStrikeRate()
                    + " (" + dto.getTotalRuns() + " runs in " + dto.getInningsBatted() + " innings).");

            if (ppBalls >= 24 && dto.getPowerplayStrikeRate() >= 135.0) {
                reasons.add("Explosive Powerplay role: struck at " + dto.getPowerplayStrikeRate()
                        + " in overs 1-6.");
            }
            if (midBalls >= 24 && dto.getMiddleOversStrikeRate() >= 135.0) {
                reasons.add("Dominated middle overs (7-15) with a strike rate of "
                        + dto.getMiddleOversStrikeRate() + ".");
            }
            if (deathBalls >= 18 && dto.getDeathOversStrikeRate() >= 155.0) {
                reasons.add("High-impact finisher: struck at " + dto.getDeathOversStrikeRate()
                        + " in the death overs.");
            }
            if (dto.getBoundaryPercentage() >= 60.0) {
                reasons.add("Boundary-heavy scoring: " + dto.getBoundaryPercentage()
                        + "% of runs came via 4s and 6s.");
            }
        }

        // 2. Bowling deployment & control
        if (dto.getInningsBowled() >= 3 && ballsBowled >= 30) {
            reasons.add("Took " + dto.getTotalWickets() + " wickets in " + dto.getInningsBowled()
                    + " innings at an economy of " + dto.getBowlingEconomy()
                    + " (" + dto.getDotBallPercentage() + "% dot balls).");

            if (dto.getDeathOversWickets() >= dto.getPowerplayWickets()
                    && dto.getDeathOversWickets() >= dto.getMiddleOversWickets()
                    && dto.getDeathOversWickets() >= 4) {
                reasons.add("Trusted death-overs strike bowler with " + dto.getDeathOversWickets()
                        + " wickets in the death phase.");
            } else if (dto.getPowerplayWickets() >= dto.getMiddleOversWickets()
                    && dto.getPowerplayWickets() >= 4) {
                reasons.add("Key new-ball threat with " + dto.getPowerplayWickets()
                        + " Powerplay wickets.");
            } else if (dto.getMiddleOversWickets() >= 5) {
                reasons.add("Effective middle-overs enforcer with " + dto.getMiddleOversWickets()
                        + " wickets in overs 7-15.");
            }
        }

        // 3. Delta vs. other coaches (proves coach-era surge)
        if (baselineRows.size() >= 3) {
            int baseRuns = 0, baseBalls = 0, baseDismissals = 0;
            int baseBallsBowled = 0, baseRunsConceded = 0;
            for (PlayerMatchStats b : baselineRows) {
                if (b.isBatted()) {
                    baseRuns += b.getRunsScored();
                    baseBalls += b.getBallsFaced();
                    if (b.isDismissed()) baseDismissals++;
                }
                if (b.isBowled()) {
                    baseBallsBowled += b.getBallsBowled();
                    baseRunsConceded += b.getRunsConceded();
                }
            }

            if (baseBalls >= 30 && dto.getInningsBatted() >= 3) {
                double baseSr = (baseRuns * 100.0) / baseBalls;
                double srDelta = dto.getStrikeRate() - baseSr;
                if (srDelta >= 8.0) {
                    reasons.add("Strike rate surged by +" + round2(srDelta) + " compared to other coaches ("
                            + round2(baseSr) + " -> " + dto.getStrikeRate() + ").");
                }
                double baseAvg = baseDismissals > 0 ? (double) baseRuns / baseDismissals : baseRuns;
                double avgDelta = dto.getBattingAverage() - baseAvg;
                if (avgDelta >= 5.0) {
                    reasons.add("Batting average jumped by +" + round2(avgDelta) + " compared to other coaches ("
                            + round2(baseAvg) + " -> " + dto.getBattingAverage() + ").");
                }
            }

            if (baseBallsBowled >= 36 && ballsBowled >= 36) {
                double baseEcon = (baseRunsConceded * 6.0) / baseBallsBowled;
                double econImprovement = baseEcon - dto.getBowlingEconomy();
                if (econImprovement >= 0.5) {
                    reasons.add("Bowling economy improved by " + round2(econImprovement)
                            + " runs/over compared to other coaches ("
                            + round2(baseEcon) + " -> " + dto.getBowlingEconomy() + ").");
                }
            }
        }

        // 4. Match-winning impact & selection trust
        if (dto.getPlayerOfMatchAwards() >= 2) {
            reasons.add("Frequent match-winner with " + dto.getPlayerOfMatchAwards()
                    + " Player of the Match awards.");
        }
        if (dto.getMatches() >= 10 && dto.getWinPercentage() >= 65.0) {
            reasons.add("Consistent XI backing (" + dto.getMatches() + " matches) with a "
                    + dto.getWinPercentage() + "% team win rate.");
        }

        if (reasons.isEmpty()) {
            reasons.add("Limited sample size (" + dto.getMatches() + " matches) under " + dto.getCoachName() + ".");
        }

        return reasons;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}