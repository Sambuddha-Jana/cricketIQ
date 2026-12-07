package com.cricketiq.controller;

import com.cricketiq.entity.CoachTenure;
import com.cricketiq.repository.CoachTenureRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coaches")
public class CoachTenureController {

    private final CoachTenureRepository coachTenureRepository;

    public CoachTenureController(CoachTenureRepository coachTenureRepository) {
        this.coachTenureRepository = coachTenureRepository;
    }

    @GetMapping
    public List<CoachTenure> getAllTenures() {
        return coachTenureRepository.findAll();
    }

    @PostMapping
    public CoachTenure addTenure(@RequestBody CoachTenure tenure) {
        return coachTenureRepository.save(tenure);
    }

    @GetMapping("/resolve")
    public Map<String, String> resolveCoach(
            @RequestParam String team,
            @RequestParam String format,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<CoachTenure> matches = coachTenureRepository.findActiveCoaches(team, format, date);
        String coach = matches.isEmpty() ? "Unknown" : matches.get(0).getCoachName();

        return Map.of(
                "team", team,
                "format", format,
                "date", date.toString(),
                "coach", coach
        );
    }
}