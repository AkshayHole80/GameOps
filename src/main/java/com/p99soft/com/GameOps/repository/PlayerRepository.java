package com.p99soft.com.GameOps.repository;

import com.p99soft.com.GameOps.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PlayerRepository extends JpaRepository<Player, String> {
    List<Player> findByRegion(String region);
}
