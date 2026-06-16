package com.p99soft.com.GameOps.service;

import com.p99soft.com.GameOps.dto.LeaderboardEntry;
import com.p99soft.com.GameOps.model.CheatFlag;
import com.p99soft.com.GameOps.model.MatchResult;
import com.p99soft.com.GameOps.model.Player;
import com.p99soft.com.GameOps.repository.CheatFlagRepository;
import com.p99soft.com.GameOps.repository.MatchResultRepository;
import com.p99soft.com.GameOps.repository.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaderboardServiceTest {
    
    @Mock
    private MatchResultRepository matchResultRepository;
    
    @Mock
    private PlayerRepository playerRepository;
    
    @Mock
    private CheatFlagRepository cheatFlagRepository;
    
    @InjectMocks
    private LeaderboardService leaderboardService;
    
    private Player player1;
    private Player player2;
    private MatchResult result1;
    private MatchResult result2;
    
    @BeforeEach
    void setUp() {
        player1 = new Player("P001", "Player1", "India", "Android", LocalDateTime.now());
        player2 = new Player("P002", "Player2", "India", "PC", LocalDateTime.now());
        
        result1 = new MatchResult();
        result1.setPlayerId("P001");
        result1.setMatchId("M001");
        result1.setScore(3200);
        result1.setKills(18);
        result1.setDeaths(4);
        result1.setAssists(6);
        result1.setPingMs(55);
        result1.setMatchDurationSeconds(420);
        
        result2 = new MatchResult();
        result2.setPlayerId("P002");
        result2.setMatchId("M001");
        result2.setScore(2800);
        result2.setKills(14);
        result2.setDeaths(5);
        result2.setAssists(4);
        result2.setPingMs(70);
        result2.setMatchDurationSeconds(430);
    }
    
    @Test
    void testGetGlobalLeaderboard() {
        // Arrange
        when(matchResultRepository.findAll()).thenReturn(Arrays.asList(result1, result2));
        when(playerRepository.findAll()).thenReturn(Arrays.asList(player1, player2));
        when(cheatFlagRepository.existsByPlayerIdAndStatus(any(), any())).thenReturn(false);
        
        // Act
        List<LeaderboardEntry> leaderboard = leaderboardService.getGlobalLeaderboard(10);
        
        // Assert
        assertNotNull(leaderboard);
        assertEquals(2, leaderboard.size());
        
        LeaderboardEntry first = leaderboard.get(0);
        assertEquals(1, first.getRank());
        assertEquals("P001", first.getPlayerId());
        assertTrue(first.getEventPoints() > 0);
    }
    
    @Test
    void testGetRegionalLeaderboard() {
        // Arrange
        when(matchResultRepository.findAll()).thenReturn(Arrays.asList(result1, result2));
        when(playerRepository.findAll()).thenReturn(Arrays.asList(player1, player2));
        when(cheatFlagRepository.existsByPlayerIdAndStatus(any(), any())).thenReturn(false);
        
        // Act
        List<LeaderboardEntry> leaderboard = leaderboardService.getRegionalLeaderboard("India", 10);
        
        // Assert
        assertNotNull(leaderboard);
        assertEquals(2, leaderboard.size());
        leaderboard.forEach(entry -> assertEquals("India", entry.getRegion()));
    }
    
    @Test
    void testFlaggedPlayersExcluded() {
        // Arrange
        when(matchResultRepository.findAll()).thenReturn(Arrays.asList(result1, result2));
        when(playerRepository.findAll()).thenReturn(Arrays.asList(player1, player2));
        when(cheatFlagRepository.existsByPlayerIdAndStatus("P001", CheatFlag.CheatStatus.FLAGGED))
            .thenReturn(true);
        when(cheatFlagRepository.existsByPlayerIdAndStatus("P002", CheatFlag.CheatStatus.FLAGGED))
            .thenReturn(false);
        
        // Act
        List<LeaderboardEntry> leaderboard = leaderboardService.getGlobalLeaderboard(10);
        
        // Assert
        assertNotNull(leaderboard);
        assertEquals(1, leaderboard.size());
        assertEquals("P002", leaderboard.get(0).getPlayerId());
    }
}
