package com.p99soft.com.GameOps.service;

import com.p99soft.com.GameOps.dto.MatchSubmissionRequest;
import com.p99soft.com.GameOps.model.Match;
import com.p99soft.com.GameOps.model.MatchResult;
import com.p99soft.com.GameOps.model.Player;
import com.p99soft.com.GameOps.model.SkillRating;
import com.p99soft.com.GameOps.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchProcessingService {
    
    private final MatchResultRepository matchResultRepository;
    private final PlayerRepository playerRepository;
    private final MatchRepository matchRepository;
    private final SkillRatingRepository skillRatingRepository;
    private final AntiCheatService antiCheatService;
    
    /**
     * Process a match submission from game server
     */
    @Transactional
    public MatchResult processMatchSubmission(MatchSubmissionRequest request) {
        log.info("Processing match submission for player: {} in match: {}", 
            request.getPlayerId(), request.getMatchId());
        
        // Create or update player
        Player player = playerRepository.findById(request.getPlayerId())
            .orElseGet(() -> {
                Player newPlayer = new Player();
                newPlayer.setPlayerId(request.getPlayerId());
                newPlayer.setUsername(request.getPlayerId()); // In real system, would come from user service
                newPlayer.setRegion(request.getRegion());
                newPlayer.setDeviceType(request.getDevice());
                newPlayer.setCreatedAt(LocalDateTime.now());
                return playerRepository.save(newPlayer);
            });
        
        // Create match if doesn't exist
        if (!matchRepository.existsById(request.getMatchId())) {
            Match match = new Match();
            match.setMatchId(request.getMatchId());
            match.setGameServerId("SERVER-" + request.getRegion());
            match.setRegion(request.getRegion());
            match.setStartedAt(LocalDateTime.now().minusSeconds(request.getMatchDurationSeconds()));
            match.setEndedAt(LocalDateTime.now());
            matchRepository.save(match);
        }
        
        // Create match result
        MatchResult result = new MatchResult();
        result.setMatchId(request.getMatchId());
        result.setPlayerId(request.getPlayerId());
        result.setScore(request.getScore());
        result.setKills(request.getKills());
        result.setDeaths(request.getDeaths());
        result.setAssists(request.getAssists());
        result.setPingMs(request.getPing());
        result.setMatchDurationSeconds(request.getMatchDurationSeconds());
        result.setSubmittedAt(LocalDateTime.now());
        
        MatchResult savedResult = matchResultRepository.save(result);
        log.info("Saved match result with ID: {}", savedResult.getId());
        
        // Update skill rating
        updateSkillRating(player.getPlayerId(), request.getScore(), request.getKills(), 
            request.getDeaths(), request.getAssists());
        
        // Trigger anti-cheat analysis
        antiCheatService.analyzeMatchResult(savedResult);
        
        return savedResult;
    }
    
    /**
     * Update player skill rating based on performance
     * Simplified rating formula: base + (kills * 2) + assists - (deaths * 1.5)
     */
    private void updateSkillRating(String playerId, int score, int kills, int deaths, int assists) {
        SkillRating rating = skillRatingRepository.findById(playerId)
            .orElse(new SkillRating(playerId, 1000.0, 0, LocalDateTime.now()));
        
        // Calculate performance delta
        double performanceDelta = (kills * 2.0) + assists - (deaths * 1.5);
        
        // Update rating with decay factor based on matches played
        double k = Math.max(10.0, 50.0 - rating.getMatchesPlayed()); // K-factor decreases with more matches
        double newRating = rating.getRating() + (performanceDelta * k / 10.0);
        
        // Clamp rating between 0 and 3000
        newRating = Math.max(0, Math.min(3000, newRating));
        
        rating.setRating(newRating);
        rating.setMatchesPlayed(rating.getMatchesPlayed() + 1);
        rating.setUpdatedAt(LocalDateTime.now());
        
        skillRatingRepository.save(rating);
        log.debug("Updated skill rating for player {} to {}", playerId, newRating);
    }
}
