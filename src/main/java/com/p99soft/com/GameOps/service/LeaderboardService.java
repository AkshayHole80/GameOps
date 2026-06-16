package com.p99soft.com.GameOps.service;

import com.p99soft.com.GameOps.dto.LeaderboardEntry;
import com.p99soft.com.GameOps.model.MatchResult;
import com.p99soft.com.GameOps.model.Player;
import com.p99soft.com.GameOps.repository.CheatFlagRepository;
import com.p99soft.com.GameOps.repository.MatchResultRepository;
import com.p99soft.com.GameOps.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

import static com.p99soft.com.GameOps.model.CheatFlag.CheatStatus.FLAGGED;
import static com.p99soft.com.GameOps.model.CheatFlag.CheatStatus.PENDING_REVIEW;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaderboardService {
    
    private final MatchResultRepository matchResultRepository;
    private final PlayerRepository playerRepository;
    private final CheatFlagRepository cheatFlagRepository;
    
    /**
     * Calculate event points based on cumulative performance
     * Formula: (Score * 0.5) + (Kills * 10) + (Assists * 5) - (Deaths * 3)
     */
    private double calculateEventPoints(List<MatchResult> results) {
        return results.stream()
            .mapToDouble(r -> (r.getScore() * 0.5) + (r.getKills() * 10) + (r.getAssists() * 5) - (r.getDeaths() * 3))
            .sum();
    }
    
    /**
     * Generate global leaderboard
     */
    public List<LeaderboardEntry> getGlobalLeaderboard(int limit) {
        log.info("Generating global leaderboard with limit: {}", limit);
        
        // Get all match results grouped by player
        Map<String, List<MatchResult>> resultsByPlayer = matchResultRepository.findAll()
            .stream()
            .collect(Collectors.groupingBy(MatchResult::getPlayerId));
        
        // Get all players
        Map<String, Player> playerMap = playerRepository.findAll()
            .stream()
            .collect(Collectors.toMap(Player::getPlayerId, p -> p));
        
        // Calculate rankings
        List<LeaderboardEntry> entries = resultsByPlayer.entrySet().stream()
            .map(entry -> {
                String playerId = entry.getKey();
                List<MatchResult> results = entry.getValue();
                Player player = playerMap.get(playerId);
                
                // Skip flagged players
                if (cheatFlagRepository.existsByPlayerIdAndStatus(playerId, FLAGGED) ||
                    cheatFlagRepository.existsByPlayerIdAndStatus(playerId, PENDING_REVIEW)) {
                    return null;
                }
                
                double eventPoints = calculateEventPoints(results);
                int totalKills = results.stream().mapToInt(MatchResult::getKills).sum();
                int totalDeaths = results.stream().mapToInt(MatchResult::getDeaths).sum();
                
                LeaderboardEntry leaderboardEntry = new LeaderboardEntry();
                leaderboardEntry.setPlayerId(playerId);
                leaderboardEntry.setUsername(player != null ? player.getUsername() : "Unknown");
                leaderboardEntry.setEventPoints(eventPoints);
                leaderboardEntry.setTotalKills(totalKills);
                leaderboardEntry.setTotalDeaths(totalDeaths);
                leaderboardEntry.setMatchesPlayed(results.size());
                leaderboardEntry.setRegion(player != null ? player.getRegion() : "Unknown");
                
                return leaderboardEntry;
            })
            .filter(Objects::nonNull)
            .sorted(Comparator
                .comparing(LeaderboardEntry::getEventPoints).reversed()
                .thenComparing(LeaderboardEntry::getTotalKills).reversed()
                .thenComparing(LeaderboardEntry::getTotalDeaths))
            .limit(limit)
            .collect(Collectors.toList());
        
        // Assign ranks
        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setRank(i + 1);
        }
        
        log.info("Generated {} leaderboard entries", entries.size());
        return entries;
    }
    
    /**
     * Generate region-specific leaderboard
     */
    public List<LeaderboardEntry> getRegionalLeaderboard(String region, int limit) {
        log.info("Generating leaderboard for region: {} with limit: {}", region, limit);
        
        List<LeaderboardEntry> globalLeaderboard = getGlobalLeaderboard(Integer.MAX_VALUE);
        
        List<LeaderboardEntry> regionalEntries = globalLeaderboard.stream()
            .filter(entry -> region.equalsIgnoreCase(entry.getRegion()))
            .limit(limit)
            .collect(Collectors.toList());
        
        // Re-assign ranks for regional leaderboard
        for (int i = 0; i < regionalEntries.size(); i++) {
            regionalEntries.get(i).setRank(i + 1);
        }
        
        log.info("Generated {} regional leaderboard entries for {}", regionalEntries.size(), region);
        return regionalEntries;
    }
}
