package com.p99soft.com.GameOps.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchmakingGroup {
    private String groupId;
    private String region;
    private Double avgSkillRating;
    private Integer avgPing;
    private List<String> playerIds;
    private Integer groupSize;
}
