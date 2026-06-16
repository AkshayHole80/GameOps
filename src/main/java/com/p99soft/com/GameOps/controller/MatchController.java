package com.p99soft.com.GameOps.controller;

import com.p99soft.com.GameOps.dto.MatchSubmissionRequest;
import com.p99soft.com.GameOps.model.MatchResult;
import com.p99soft.com.GameOps.service.MatchProcessingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
@Slf4j
public class MatchController {
    
    private final MatchProcessingService matchProcessingService;
    
    /**
     * Submit match results from game server
     * POST /api/matches/submit
     */
    @PostMapping("/submit")
    public ResponseEntity<MatchResult> submitMatch(@Valid @RequestBody MatchSubmissionRequest request) {
        log.info("Received match submission: {}", request);
        MatchResult result = matchProcessingService.processMatchSubmission(request);
        return ResponseEntity.ok(result);
    }
}
