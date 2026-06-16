package com.p99soft.com.GameOps.controller;

import com.p99soft.com.GameOps.dto.SuspiciousPlayerReport;
import com.p99soft.com.GameOps.service.AntiCheatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
public class AntiCheatController {
    
    private final AntiCheatService antiCheatService;
    
    /**
     * Get all flagged/suspicious players
     * GET /api/admin/flagged-players
     */
    @GetMapping("/flagged-players")
    public ResponseEntity<List<SuspiciousPlayerReport>> getFlaggedPlayers() {
        log.info("Fetching all flagged players");
        List<SuspiciousPlayerReport> reports = antiCheatService.getSuspiciousPlayers();
        return ResponseEntity.ok(reports);
    }
}
