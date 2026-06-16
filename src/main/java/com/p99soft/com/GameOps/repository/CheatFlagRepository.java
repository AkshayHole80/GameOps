package com.p99soft.com.GameOps.repository;

import com.p99soft.com.GameOps.model.CheatFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CheatFlagRepository extends JpaRepository<CheatFlag, Long> {
    List<CheatFlag> findByPlayerId(String playerId);
    List<CheatFlag> findByStatus(CheatFlag.CheatStatus status);
    boolean existsByPlayerIdAndStatus(String playerId, CheatFlag.CheatStatus status);
}
