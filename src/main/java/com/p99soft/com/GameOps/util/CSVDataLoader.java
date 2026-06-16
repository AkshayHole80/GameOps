package com.p99soft.com.GameOps.util;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import com.p99soft.com.GameOps.dto.MatchSubmissionRequest;
import com.p99soft.com.GameOps.service.MatchProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CSVDataLoader implements CommandLineRunner {
    
    private final MatchProcessingService matchProcessingService;
    
    @Override
    public void run(String... args) throws Exception {
        loadSampleData();
    }
    
    private void loadSampleData() {
        try {
            ClassPathResource resource = new ClassPathResource("sample-data.csv");
            
            if (!resource.exists()) {
                log.info("No sample data file found, skipping data load");
                return;
            }
            
            try (CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()))) {
                List<String[]> rows = reader.readAll();
                
                // Skip header row
                for (int i = 1; i < rows.size(); i++) {
                    String[] row = rows.get(i);
                    
                    try {
                        MatchSubmissionRequest request = new MatchSubmissionRequest();
                        request.setPlayerId(row[0]);
                        request.setMatchId(row[1]);
                        request.setRegion(row[2]);
                        request.setDevice(row[3]);
                        request.setPing(Integer.parseInt(row[4]));
                        request.setScore(Integer.parseInt(row[5]));
                        request.setKills(Integer.parseInt(row[6]));
                        request.setDeaths(Integer.parseInt(row[7]));
                        request.setMatchDurationSeconds(Integer.parseInt(row[8]));
                        request.setAssists(row.length > 9 ? Integer.parseInt(row[9]) : 0);
                        
                        matchProcessingService.processMatchSubmission(request);
                        log.debug("Loaded match data for player: {}", request.getPlayerId());
                    } catch (Exception e) {
                        log.error("Error processing row {}: {}", i, e.getMessage());
                    }
                }
                
                log.info("Successfully loaded {} match records from CSV", rows.size() - 1);
            }
        } catch (IOException | CsvException e) {
            log.error("Error loading sample data: {}", e.getMessage());
        }
    }
}
