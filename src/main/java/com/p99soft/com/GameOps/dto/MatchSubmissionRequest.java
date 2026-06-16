package com.p99soft.com.GameOps.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchSubmissionRequest {
    
    @NotBlank(message = "Player ID is required")
    private String playerId;
    
    @NotBlank(message = "Match ID is required")
    private String matchId;
    
    @NotBlank(message = "Region is required")
    private String region;
    
    @NotBlank(message = "Device is required")
    private String device;
    
    @NotNull(message = "Ping is required")
    @Min(value = 0, message = "Ping must be positive")
    private Integer ping;
    
    @NotNull(message = "Score is required")
    @Min(value = 0, message = "Score must be positive")
    private Integer score;
    
    @NotNull(message = "Kills is required")
    @Min(value = 0, message = "Kills must be positive")
    private Integer kills;
    
    @NotNull(message = "Deaths is required")
    @Min(value = 0, message = "Deaths must be positive")
    private Integer deaths;
    
    @NotNull(message = "Match duration is required")
    @Min(value = 1, message = "Match duration must be at least 1 second")
    private Integer matchDurationSeconds;
    
    private Integer assists = 0;  
}
