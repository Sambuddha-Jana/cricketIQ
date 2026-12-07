package com.cricketiq.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
        name = "player_match_stats",
        indexes = {
                @Index(name = "idx_pms_coach_format", columnList = "coachName, format"),
                @Index(name = "idx_pms_player_coach", columnList = "playerName, coachName")
        }
)
public class PlayerMatchStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private MatchRecord matchRecord;

    @Column(nullable = false)
    private String playerName;

    @Column(nullable = false)
    private String team;

    @Column(nullable = false)
    private String format;

    @Column(nullable = false)
    private String coachName;

    @Column(nullable = false)
    private LocalDate matchDate;

    private boolean teamWon;
    private boolean playerOfMatch;

    // Batting metrics
    private boolean batted;
    private int runsScored;
    private int ballsFaced;
    private int fours;
    private int sixes;
    private boolean dismissed;

    // Batting phase splits (used to explain "Why")
    private int powerplayRuns;
    private int powerplayBalls;
    private int middleOversRuns;
    private int middleOversBalls;
    private int deathOversRuns;
    private int deathOversBalls;

    // Bowling metrics
    private boolean bowled;
    private int ballsBowled;
    private int runsConceded;
    private int wicketsTaken;
    private int dotBallsBowled;

    // Bowling phase splits (used to explain "Why")
    private int powerplayWickets;
    private int middleOversWickets;
    private int deathOversWickets;

    public PlayerMatchStats() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MatchRecord getMatchRecord() {
        return matchRecord;
    }

    public void setMatchRecord(MatchRecord matchRecord) {
        this.matchRecord = matchRecord;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getCoachName() {
        return coachName;
    }

    public void setCoachName(String coachName) {
        this.coachName = coachName;
    }

    public LocalDate getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(LocalDate matchDate) {
        this.matchDate = matchDate;
    }

    public boolean isTeamWon() {
        return teamWon;
    }

    public void setTeamWon(boolean teamWon) {
        this.teamWon = teamWon;
    }

    public boolean isPlayerOfMatch() {
        return playerOfMatch;
    }

    public void setPlayerOfMatch(boolean playerOfMatch) {
        this.playerOfMatch = playerOfMatch;
    }

    public boolean isBatted() {
        return batted;
    }

    public void setBatted(boolean batted) {
        this.batted = batted;
    }

    public int getRunsScored() {
        return runsScored;
    }

    public void setRunsScored(int runsScored) {
        this.runsScored = runsScored;
    }

    public int getBallsFaced() {
        return ballsFaced;
    }

    public void setBallsFaced(int ballsFaced) {
        this.ballsFaced = ballsFaced;
    }

    public int getFours() {
        return fours;
    }

    public void setFours(int fours) {
        this.fours = fours;
    }

    public int getSixes() {
        return sixes;
    }

    public void setSixes(int sixes) {
        this.sixes = sixes;
    }

    public boolean isDismissed() {
        return dismissed;
    }

    public void setDismissed(boolean dismissed) {
        this.dismissed = dismissed;
    }

    public int getPowerplayRuns() {
        return powerplayRuns;
    }

    public void setPowerplayRuns(int powerplayRuns) {
        this.powerplayRuns = powerplayRuns;
    }

    public int getPowerplayBalls() {
        return powerplayBalls;
    }

    public void setPowerplayBalls(int powerplayBalls) {
        this.powerplayBalls = powerplayBalls;
    }

    public int getMiddleOversRuns() {
        return middleOversRuns;
    }

    public void setMiddleOversRuns(int middleOversRuns) {
        this.middleOversRuns = middleOversRuns;
    }

    public int getMiddleOversBalls() {
        return middleOversBalls;
    }

    public void setMiddleOversBalls(int middleOversBalls) {
        this.middleOversBalls = middleOversBalls;
    }

    public int getDeathOversRuns() {
        return deathOversRuns;
    }

    public void setDeathOversRuns(int deathOversRuns) {
        this.deathOversRuns = deathOversRuns;
    }

    public int getDeathOversBalls() {
        return deathOversBalls;
    }

    public void setDeathOversBalls(int deathOversBalls) {
        this.deathOversBalls = deathOversBalls;
    }

    public boolean isBowled() {
        return bowled;
    }

    public void setBowled(boolean bowled) {
        this.bowled = bowled;
    }

    public int getBallsBowled() {
        return ballsBowled;
    }

    public void setBallsBowled(int ballsBowled) {
        this.ballsBowled = ballsBowled;
    }

    public int getRunsConceded() {
        return runsConceded;
    }

    public void setRunsConceded(int runsConceded) {
        this.runsConceded = runsConceded;
    }

    public int getWicketsTaken() {
        return wicketsTaken;
    }

    public void setWicketsTaken(int wicketsTaken) {
        this.wicketsTaken = wicketsTaken;
    }

    public int getDotBallsBowled() {
        return dotBallsBowled;
    }

    public void setDotBallsBowled(int dotBallsBowled) {
        this.dotBallsBowled = dotBallsBowled;
    }

    public int getPowerplayWickets() {
        return powerplayWickets;
    }

    public void setPowerplayWickets(int powerplayWickets) {
        this.powerplayWickets = powerplayWickets;
    }

    public int getMiddleOversWickets() {
        return middleOversWickets;
    }

    public void setMiddleOversWickets(int middleOversWickets) {
        this.middleOversWickets = middleOversWickets;
    }

    public int getDeathOversWickets() {
        return deathOversWickets;
    }

    public void setDeathOversWickets(int deathOversWickets) {
        this.deathOversWickets = deathOversWickets;
    }
}