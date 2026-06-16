package com.p99soft.com.GameOps.repository;

import com.p99soft.com.GameOps.model.MatchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {
    List<MatchResult> findByPlayerId(String playerId);
    List<MatchResult> findByMatchId(String matchId);
    
    @Query("SELECT AVG(mr.score) FROM MatchResult mr")
    Double findAverageScore();
    
    @Query("SELECT AVG(mr.kills) FROM MatchResult mr")
    Double findAverageKills();
    
    @Query("SELECT AVG(CAST(mr.kills AS double) / NULLIF(mr.deaths, 0)) FROM MatchResult mr WHERE mr.deaths > 0")
    Double findAverageKDRatio();
}
