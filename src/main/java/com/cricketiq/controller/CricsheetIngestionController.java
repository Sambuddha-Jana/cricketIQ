package com.cricketiq.controller;

import com.cricketiq.dto.IngestionSummaryDTO;
import com.cricketiq.service.CricsheetIngestionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ingest/cricsheet")
public class CricsheetIngestionController {

    private final CricsheetIngestionService ingestionService;

    public CricsheetIngestionController(CricsheetIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    // Example: POST /api/ingest/cricsheet/remote?format=T20&team=India&limit=25
    // Pass limit=0 to import all matching matches in the archive
    @PostMapping("/remote")
    public IngestionSummaryDTO ingestRemote(
            @RequestParam(defaultValue = "T20") String format,
            @RequestParam(defaultValue = "India") String team,
            @RequestParam(defaultValue = "25") int limit) {
        return ingestionService.ingestFromRemoteZip(format, team, limit);
    }

    // Example: POST /api/ingest/cricsheet/local?team=India&limit=25
    @PostMapping("/local")
    public IngestionSummaryDTO ingestLocal(
            @RequestParam(defaultValue = "India") String team,
            @RequestParam(defaultValue = "0") int limit) {
        return ingestionService.ingestFromLocalDirectory(team, limit);
    }
}