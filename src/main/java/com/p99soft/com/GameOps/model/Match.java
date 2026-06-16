package com.p99soft.com.GameOps.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Match {
    
    @Id
    @Column(length = 50)
    private String matchId;
    
    @Column(nullable = false, length = 50)
    private String gameServerId;
    
    @Column(nullable = false, length = 50)
    private String region;
    
    @Column(nullable = false)
    private LocalDateTime startedAt;
    
    @Column(nullable = false)
    private LocalDateTime endedAt;
}
