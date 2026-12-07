package com.cricketiq.dto;

import java.util.List;

public class PlayerCoachImpactDTO {

    private String playerName;
    private String coachName;
    private String format;

    private int matches;
    private int wins;
    private double winPercentage;
    private int playerOfMatchAwards;

    // Batting
    private int inningsBatted;
    private int totalRuns;
    private double battingAverage;
    private double strikeRate;
    private double powerplayStrikeRate;
    private double middleOversStrikeRate;
    private double deathOversStrikeRate;
    private double boundaryPercentage;

    // Bowling
    private int inningsBowled;
    private int totalWickets;
    private double bowlingEconomy;
    private double bowlingAverage;
    private double dotBallPercentage;
    private int powerplayWickets;
    private int middleOversWickets;
    private int deathOversWickets;

    // Attribution
    private double successScore;
    private List<String> whySuccessful;

    public PlayerCoachImpactDTO() {
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getCoachName() {
        return coachName;
    }

    public void setCoachName(String coachName) {
        this.coachName = coachName;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public int getMatches() {
        return matches;
    }

    public void setMatches(int matches) {
        this.matches = matches;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public double getWinPercentage() {
        return winPercentage;
    }

    public void setWinPercentage(double winPercentage) {
        this.winPercentage = winPercentage;
    }

    public int getPlayerOfMatchAwards() {
        return playerOfMatchAwards;
    }

    public void setPlayerOfMatchAwards(int playerOfMatchAwards) {
        this.playerOfMatchAwards = playerOfMatchAwards;
    }

    public int getInningsBatted() {
        return inningsBatted;
    }

    public void setInningsBatted(int inningsBatted) {
        this.inningsBatted = inningsBatted;
    }

    public int getTotalRuns() {
        return totalRuns;
    }

    public void setTotalRuns(int totalRuns) {
        this.totalRuns = totalRuns;
    }

    public double getBattingAverage() {
        return battingAverage;
    }

    public void setBattingAverage(double battingAverage) {
        this.battingAverage = battingAverage;
    }

    public double getStrikeRate() {
        return strikeRate;
    }

    public void setStrikeRate(double strikeRate) {
        this.strikeRate = strikeRate;
    }

    public double getPowerplayStrikeRate() {
        return powerplayStrikeRate;
    }

    public void setPowerplayStrikeRate(double powerplayStrikeRate) {
        this.powerplayStrikeRate = powerplayStrikeRate;
    }

    public double getMiddleOversStrikeRate() {
        return middleOversStrikeRate;
    }

    public void setMiddleOversStrikeRate(double middleOversStrikeRate) {
        this.middleOversStrikeRate = middleOversStrikeRate;
    }

    public double getDeathOversStrikeRate() {
        return deathOversStrikeRate;
    }

    public void setDeathOversStrikeRate(double deathOversStrikeRate) {
        this.deathOversStrikeRate = deathOversStrikeRate;
    }

    public double getBoundaryPercentage() {
        return boundaryPercentage;
    }

    public void setBoundaryPercentage(double boundaryPercentage) {
        this.boundaryPercentage = boundaryPercentage;
    }

    public int getInningsBowled() {
        return inningsBowled;
    }

    public void setInningsBowled(int inningsBowled) {
        this.inningsBowled = inningsBowled;
    }

    public int getTotalWickets() {
        return totalWickets;
    }

    public void setTotalWickets(int totalWickets) {
        this.totalWickets = totalWickets;
    }

    public double getBowlingEconomy() {
        return bowlingEconomy;
    }

    public void setBowlingEconomy(double bowlingEconomy) {
        this.bowlingEconomy = bowlingEconomy;
    }

    public double getBowlingAverage() {
        return bowlingAverage;
    }

    public void setBowlingAverage(double bowlingAverage) {
        this.bowlingAverage = bowlingAverage;
    }

    public double getDotBallPercentage() {
        return dotBallPercentage;
    }

    public void setDotBallPercentage(double dotBallPercentage) {
        this.dotBallPercentage = dotBallPercentage;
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

    public double getSuccessScore() {
        return successScore;
    }

    public void setSuccessScore(double successScore) {
        this.successScore = successScore;
    }

    public List<String> getWhySuccessful() {
        return whySuccessful;
    }

    public void setWhySuccessful(List<String> whySuccessful) {
        this.whySuccessful = whySuccessful;
    }
}