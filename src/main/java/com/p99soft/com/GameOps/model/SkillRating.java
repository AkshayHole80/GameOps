package com.p99soft.com.GameOps.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "skill_ratings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillRating {
    
    @Id
    @Column(length = 50)
    private String playerId;
    
    @Column(nullable = false)
    private Double rating = 1000.0; // Default starting rating
    
    @Column(nullable = false)
    private Integer matchesPlayed = 0;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
}
