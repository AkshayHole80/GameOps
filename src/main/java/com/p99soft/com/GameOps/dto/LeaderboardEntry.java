package com.p99soft.com.GameOps.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardEntry {
    private Integer rank;
    private String playerId;
    private String username;
    private Double eventPoints;
    private Integer totalKills;
    private Integer totalDeaths;
    private Integer matchesPlayed;
    private String region;
}
