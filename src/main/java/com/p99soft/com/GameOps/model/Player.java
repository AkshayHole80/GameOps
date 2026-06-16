package com.p99soft.com.GameOps.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "players", indexes = {
    @Index(name = "idx_player_region", columnList = "region")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Player {
    
    @Id
    @Column(length = 50)
    private String playerId;
    
    @Column(nullable = false, length = 100)
    private String username;
    
    @Column(nullable = false, length = 50)
    private String region;
    
    @Column(length = 20)
    private String deviceType;
    
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
