package com.p99soft.com.GameOps.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "cheat_flags", indexes = {
    @Index(name = "idx_player_status", columnList = "playerId,status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheatFlag {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 50)
    private String playerId;
    
    @Column(nullable = false, length = 50)
    private String matchId;
    
    @Column(nullable = false)
    private Double riskScore;
    
    @Column(length = 1000)
    private String reason;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CheatStatus status = CheatStatus.WATCHLIST;
    
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    public enum CheatStatus {
        CLEAN,
        WATCHLIST,
        PENDING_REVIEW,
        FLAGGED
    }
}
