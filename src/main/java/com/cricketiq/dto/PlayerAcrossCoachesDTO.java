package com.cricketiq.dto;

import java.util.List;

public class PlayerAcrossCoachesDTO {

    private String playerName;
    private String format;
    private String bestCoach;
    private String bestCoachVerdict;
    private List<PlayerCoachImpactDTO> coachBreakdowns;

    public PlayerAcrossCoachesDTO(String playerName, String format, String bestCoach,
                                  String bestCoachVerdict, List<PlayerCoachImpactDTO> coachBreakdowns) {
        this.playerName = playerName;
        this.format = format;
        this.bestCoach = bestCoach;
        this.bestCoachVerdict = bestCoachVerdict;
        this.coachBreakdowns = coachBreakdowns;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getFormat() {
        return format;
    }

    public String getBestCoach() {
        return bestCoach;
    }

    public String getBestCoachVerdict() {
        return bestCoachVerdict;
    }

    public List<PlayerCoachImpactDTO> getCoachBreakdowns() {
        return coachBreakdowns;
    }
}