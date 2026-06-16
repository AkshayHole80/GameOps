package com.p99soft.com.GameOps.controller;

import com.p99soft.com.GameOps.dto.LeaderboardEntry;
import com.p99soft.com.GameOps.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@Slf4j
public class LeaderboardController {
    
    private final LeaderboardService leaderboardService;
    
    /**
     * Get global leaderboard
     * GET /api/leaderboard/global?limit=100
     */
    @GetMapping("/global")
    public ResponseEntity<List<LeaderboardEntry>> getGlobalLeaderboard(
            @RequestParam(defaultValue = "100") int limit) {
        log.info("Fetching global leaderboard with limit: {}", limit);
        List<LeaderboardEntry> leaderboard = leaderboardService.getGlobalLeaderboard(limit);
        return ResponseEntity.ok(leaderboard);
    }
    
    /**
     * Get regional leaderboard
     * GET /api/leaderboard/region/{region}?limit=100
     */
    @GetMapping("/region/{region}")
    public ResponseEntity<List<LeaderboardEntry>> getRegionalLeaderboard(
            @PathVariable String region,
            @RequestParam(defaultValue = "100") int limit) {
        log.info("Fetching leaderboard for region: {} with limit: {}", region, limit);
        List<LeaderboardEntry> leaderboard = leaderboardService.getRegionalLeaderboard(region, limit);
        return ResponseEntity.ok(leaderboard);
    }
}
