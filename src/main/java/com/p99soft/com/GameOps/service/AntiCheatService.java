package com.p99soft.com.GameOps.service;

import com.p99soft.com.GameOps.dto.SuspiciousPlayerReport;
import com.p99soft.com.GameOps.model.CheatFlag;
import com.p99soft.com.GameOps.model.MatchResult;
import com.p99soft.com.GameOps.model.Player;
import com.p99soft.com.GameOps.repository.CheatFlagRepository;
import com.p99soft.com.GameOps.repository.MatchResultRepository;
import com.p99soft.com.GameOps.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AntiCheatService {
    
    private final MatchResultRepository matchResultRepository;
    private final CheatFlagRepository cheatFlagRepository;
    private final PlayerRepository playerRepository;
    
    // Game-defined limits
    private static final int MAX_KILLS_PER_MATCH = 50;
    private static final int MAX_SCORE = 100000;
    private static final int MIN_MATCH_DURATION = 60; // seconds
    
    /**
     * Analyze a match result for suspicious behavior
     */
    public void analyzeMatchResult(MatchResult result) {
        log.debug("Analyzing match result for player: {}", result.getPlayerId());
        
        double riskScore = 0.0;
        List<String> reasons = new ArrayList<>();
        
        // Layer 1: Hard Rules - Impossible values
        if (result.getKills() > MAX_KILLS_PER_MATCH) {
            riskScore += 100.0;
            reasons.add("Impossible kill count: " + result.getKills());
        }
        
        if (result.getScore() > MAX_SCORE) {
            riskScore += 100.0;
            reasons.add("Score exceeds maximum: " + result.getScore());
        }
        
        if (result.getMatchDurationSeconds() < 0) {
            riskScore += 100.0;
            reasons.add("Negative match duration");
        }
        
        // Layer 2: Statistical Analysis - Abnormal patterns
        Double avgScore = matchResultRepository.findAverageScore();
        Double avgKills = matchResultRepository.findAverageKills();
        Double avgKD = matchResultRepository.findAverageKDRatio();
        
        if (avgScore != null && result.getScore() > avgScore * 5) {
            riskScore += 40.0;
            reasons.add(String.format("Score %.0fx higher than average", result.getScore() / avgScore));
        }
        
        if (avgKills != null && result.getKills() > avgKills * 5) {
            riskScore += 40.0;
            reasons.add(String.format("Kills %.0fx higher than average", result.getKills() / avgKills));
        }
        
        // Extremely high K/D ratio
        if (result.getDeaths() == 0 && result.getKills() > 20) {
            riskScore += 50.0;
            reasons.add("Perfect match: " + result.getKills() + " kills, 0 deaths");
        }
        
        // High score in short duration
        double scorePerMinute = (double) result.getScore() / (result.getMatchDurationSeconds() / 60.0);
        if (scorePerMinute > 5000) {
            riskScore += 35.0;
            reasons.add(String.format("Extremely high score/minute: %.0f", scorePerMinute));
        }
        
        // Layer 3: Behavioral Analysis - Historical patterns
        List<MatchResult> playerHistory = matchResultRepository.findByPlayerId(result.getPlayerId());
        if (playerHistory.size() > 3) {
            double avgPlayerScore = playerHistory.stream()
                .mapToInt(MatchResult::getScore)
                .average()
                .orElse(0.0);
            
            // Sudden performance spike
            if (result.getScore() > avgPlayerScore * 3) {
                riskScore += 30.0;
                reasons.add("Sudden performance spike detected");
            }
        }
        
        // Flag if risk score is significant
        if (riskScore > 50.0) {
            CheatFlag flag = new CheatFlag();
            flag.setPlayerId(result.getPlayerId());
            flag.setMatchId(result.getMatchId());
            flag.setRiskScore(riskScore);
            flag.setReason(String.join("; ", reasons));
            
            // Determine status based on risk score
            if (riskScore >= 100.0) {
                flag.setStatus(CheatFlag.CheatStatus.FLAGGED);
            } else if (riskScore >= 80.0) {
                flag.setStatus(CheatFlag.CheatStatus.PENDING_REVIEW);
            } else {
                flag.setStatus(CheatFlag.CheatStatus.WATCHLIST);
            }
            
            cheatFlagRepository.save(flag);
            log.warn("Flagged player {} with risk score {} - Reason: {}", 
                result.getPlayerId(), riskScore, flag.getReason());
        }
    }
    
    /**
     * Get all suspicious players
     */
    public List<SuspiciousPlayerReport> getSuspiciousPlayers() {
        List<CheatFlag> flags = cheatFlagRepository.findAll();
        
        return flags.stream()
            .map(flag -> {
                Player player = playerRepository.findById(flag.getPlayerId()).orElse(null);
                
                SuspiciousPlayerReport report = new SuspiciousPlayerReport();
                report.setPlayerId(flag.getPlayerId());
                report.setUsername(player != null ? player.getUsername() : "Unknown");
                report.setMatchId(flag.getMatchId());
                report.setRiskScore(flag.getRiskScore());
                report.setReason(flag.getReason());
                report.setStatus(flag.getStatus());
                
                return report;
            })
            .collect(Collectors.toList());
    }
}
