
package com.cricketiq.controller;

import com.cricketiq.dto.CricketApiResponse;
import com.cricketiq.service.CricketApiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.cricketiq.dto.MatchInfoResponse;
import org.springframework.web.bind.annotation.PathVariable;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/cricket")
public class CricketApiController {

    private final CricketApiService cricketApiService;

    public CricketApiController(CricketApiService cricketApiService) {
        this.cricketApiService = cricketApiService;
    }

    @GetMapping("/matches")
    public CricketApiResponse getMatches() {

        return cricketApiService.getMatches();
    }

    @GetMapping("/matches/{matchId}")
    public MatchInfoResponse getMatchDetails(
            @PathVariable String matchId) {

        return cricketApiService.getMatchDetails(matchId);
    }

    @GetMapping("/matches/{matchId}/scorecard")
    public JsonNode getMatchScorecard(@PathVariable String matchId) {

        return cricketApiService.getMatchScorecard(matchId);
    }

}
