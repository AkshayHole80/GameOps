package com.p99soft.com.GameOps.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "match_results", indexes = {
    @Index(name = "idx_match_player", columnList = "matchId,playerId"),
    @Index(name = "idx_player_submitted", columnList = "playerId,submittedAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 50)
    private String matchId;
    
    @Column(nullable = false, length = 50)
    private String playerId;
    
    @Column(nullable = false)
    private Integer score;
    
    @Column(nullable = false)
    private Integer kills;
    
    @Column(nullable = false)
    private Integer deaths;
    
    @Column(nullable = false)
    private Integer assists;
    
    @Column(nullable = false)
    private Integer pingMs;
    
    @Column(nullable = false)
    private Integer matchDurationSeconds;
    
    @Column(nullable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();
}
