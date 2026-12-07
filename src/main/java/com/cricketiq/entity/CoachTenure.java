package com.cricketiq.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "coach_tenures")
public class CoachTenure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String coachName;

    @Column(nullable = false)
    private String team;

    @Column(nullable = false)
    private String format; // "ALL", "T20", "ODI", "Test"

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate; // null means currently active

    public CoachTenure() {
    }

    public CoachTenure(String coachName, String team, String format, LocalDate startDate, LocalDate endDate) {
        this.coachName = coachName;
        this.team = team;
        this.format = format;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCoachName() {
        return coachName;
    }

    public void setCoachName(String coachName) {
        this.coachName = coachName;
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}