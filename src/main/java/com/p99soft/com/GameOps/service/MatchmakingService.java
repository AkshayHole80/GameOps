package com.p99soft.com.GameOps.service;

import com.p99soft.com.GameOps.dto.MatchmakingGroup;
import com.p99soft.com.GameOps.model.Player;
import com.p99soft.com.GameOps.model.SkillRating;
import com.p99soft.com.GameOps.repository.PlayerRepository;
import com.p99soft.com.GameOps.repository.SkillRatingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchmakingService {
    
    private final PlayerRepository playerRepository;
    private final SkillRatingRepository skillRatingRepository;
    
    private static final int TEAM_SIZE = 5; // Players per match
    private static final double SKILL_RANGE = 200.0; // Acceptable skill difference
    
    /**
     * Create matchmaking groups based on region, skill, and other factors
     */
    public List<MatchmakingGroup> createMatchmakingGroups() {
        log.info("Creating matchmaking groups");
        
        List<MatchmakingGroup> groups = new ArrayList<>();
        
        // Get all players grouped by region
        Map<String, List<Player>> playersByRegion = playerRepository.findAll()
            .stream()
            .collect(Collectors.groupingBy(Player::getRegion));
        
        // Create matches for each region
        playersByRegion.forEach((region, players) -> {
            log.debug("Creating matches for region: {} with {} players", region, players.size());
            
            // Get skill ratings for these players
            List<PlayerWithSkill> playersWithSkill = players.stream()
                .map(player -> {
                    SkillRating rating = skillRatingRepository.findById(player.getPlayerId())
                        .orElse(new SkillRating(player.getPlayerId(), 1000.0, 0, null));
                    return new PlayerWithSkill(player, rating.getRating());
                })
                .sorted(Comparator.comparing(PlayerWithSkill::getSkillRating))
                .collect(Collectors.toList());
            
            // Group players by similar skill levels
            for (int i = 0; i < playersWithSkill.size(); i += TEAM_SIZE) {
                if (i + TEAM_SIZE <= playersWithSkill.size()) {
                    List<PlayerWithSkill> group = playersWithSkill.subList(i, i + TEAM_SIZE);
                    
                    double maxSkill = group.stream()
                        .mapToDouble(PlayerWithSkill::getSkillRating)
                        .max()
                        .orElse(0);
                    double minSkill = group.stream()
                        .mapToDouble(PlayerWithSkill::getSkillRating)
                        .min()
                        .orElse(0);
                    
                    // Only create group if skill difference is acceptable
                    if (maxSkill - minSkill <= SKILL_RANGE) {
                        MatchmakingGroup matchGroup = new MatchmakingGroup();
                        matchGroup.setGroupId(UUID.randomUUID().toString());
                        matchGroup.setRegion(region);
                        matchGroup.setAvgSkillRating(group.stream()
                            .mapToDouble(PlayerWithSkill::getSkillRating)
                            .average()
                            .orElse(1000.0));
                        matchGroup.setPlayerIds(group.stream()
                            .map(p -> p.getPlayer().getPlayerId())
                            .collect(Collectors.toList()));
                        matchGroup.setGroupSize(group.size());
                        matchGroup.setAvgPing(0); // Would be calculated from recent matches
                        
                        groups.add(matchGroup);
                    }
                }
            }
        });
        
        log.info("Created {} matchmaking groups", groups.size());
        return groups;
    }
    
    /**
     * Helper class to pair player with skill rating
     */
    private static class PlayerWithSkill {
        private final Player player;
        private final double skillRating;
        
        public PlayerWithSkill(Player player, double skillRating) {
            this.player = player;
            this.skillRating = skillRating;
        }
        
        public Player getPlayer() {
            return player;
        }
        
        public double getSkillRating() {
            return skillRating;
        }
    }
}
