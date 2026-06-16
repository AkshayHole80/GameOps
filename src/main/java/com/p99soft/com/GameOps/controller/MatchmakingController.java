package com.p99soft.com.GameOps.controller;

import com.p99soft.com.GameOps.dto.MatchmakingGroup;
import com.p99soft.com.GameOps.service.MatchmakingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/matchmaking")
@RequiredArgsConstructor
@Slf4j
public class MatchmakingController {
    
    private final MatchmakingService matchmakingService;
    
    /**
     * Get suggested matchmaking groups
     * GET /api/matchmaking/groups
     */
    @GetMapping("/groups")
    public ResponseEntity<List<MatchmakingGroup>> getMatchmakingGroups() {
        log.info("Fetching matchmaking groups");
        List<MatchmakingGroup> groups = matchmakingService.createMatchmakingGroups();
        return ResponseEntity.ok(groups);
    }
}
