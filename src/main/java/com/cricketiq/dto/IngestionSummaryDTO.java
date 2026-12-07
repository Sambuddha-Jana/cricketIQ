package com.cricketiq.dto;

public class IngestionSummaryDTO {

    private String source;
    private String teamFilter;
    private int filesScanned;
    private int matchesImported;
    private int matchesSkippedDuplicate;
    private int matchesFilteredOut;
    private int errors;

    public IngestionSummaryDTO(String source, String teamFilter, int filesScanned,
                               int matchesImported, int matchesSkippedDuplicate,
                               int matchesFilteredOut, int errors) {
        this.source = source;
        this.teamFilter = teamFilter;
        this.filesScanned = filesScanned;
        this.matchesImported = matchesImported;
        this.matchesSkippedDuplicate = matchesSkippedDuplicate;
        this.matchesFilteredOut = matchesFilteredOut;
        this.errors = errors;
    }

    public String getSource() {
        return source;
    }

    public String getTeamFilter() {
        return teamFilter;
    }

    public int getFilesScanned() {
        return filesScanned;
    }

    public int getMatchesImported() {
        return matchesImported;
    }

    public int getMatchesSkippedDuplicate() {
        return matchesSkippedDuplicate;
    }

    public int getMatchesFilteredOut() {
        return matchesFilteredOut;
    }

    public int getErrors() {
        return errors;
    }
}