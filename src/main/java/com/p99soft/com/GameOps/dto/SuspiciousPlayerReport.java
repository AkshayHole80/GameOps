package com.p99soft.com.GameOps.dto;

import com.p99soft.com.GameOps.model.CheatFlag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuspiciousPlayerReport {
    private String playerId;
    private String username;
    private String matchId;
    private Double riskScore;
    private String reason;
    private CheatFlag.CheatStatus status;
}
