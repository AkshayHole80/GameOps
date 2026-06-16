# Game Ops System - Multiplayer Event Infrastructure

A Java Spring Boot backend system for managing multiplayer game events, including leaderboards, anti-cheat detection, and matchmaking.

## Features

- **Match Processing**: Validate and store match results from game servers
- **Fair Leaderboard System**: Global and regional rankings with tie-breaker logic
- **Anti-Cheat Detection**: Three-layer suspicious activity detection
- **Matchmaking**: Skill-based player grouping system
- **REST API**: Complete API for all game operations
- **Monitoring**: Spring Boot Actuator for health checks and metrics



 

##  Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- (Optional) PostgreSQL 14+ for production
- (Optional) Redis for production leaderboards

### Running the Application

1. **Clone and build**:
```bash
cd GameOps
./mvnw clean install
```

2. **Run the application**:
```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

3. **Access H2 Console** (for debugging):
```
URL: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:gameops
Username: sa
Password: (leave empty)
```

### Sample Data

The application automatically loads sample match data from `sample-data.csv` on startup, including:
- 30 match records
- 20 unique players
- Multiple regions (India, SEA, Europe)
- One suspicious player (P003) with impossible stats

## 📡 API Endpoints

### Match Submission

**POST** `/api/matches/submit`

Submit match results from game server.

**Request Body**:
```json
{
  "playerId": "P001",
  "matchId": "M001",
  "region": "India",
  "device": "Android",
  "ping": 55,
  "score": 3200,
  "kills": 18,
  "deaths": 4,
  "assists": 6,
  "matchDurationSeconds": 420
}
```

**Response**: Match result object with ID

**Example**:
```bash
curl -X POST http://localhost:8080/api/matches/submit \
  -H "Content-Type: application/json" \
  -d '{
    "playerId": "P100",
    "matchId": "M100",
    "region": "India",
    "device": "PC",
    "ping": 45,
    "score": 3500,
    "kills": 20,
    "deaths": 5,
    "assists": 8,
    "matchDurationSeconds": 450
  }'
```

### Leaderboard

**GET** `/api/leaderboard/global?limit=100`

Get global leaderboard rankings.

**Query Parameters**:
- `limit` (optional, default=100): Number of entries to return

**Response**:
```json
[
  {
    "rank": 1,
    "playerId": "P004",
    "username": "P004",
    "eventPoints": 7105.0,
    "totalKills": 41,
    "totalDeaths": 11,
    "matchesPlayed": 2,
    "region": "India"
  }
]
```

**Example**:
```bash
curl http://localhost:8080/api/leaderboard/global?limit=10
```

**GET** `/api/leaderboard/region/{region}?limit=100`

Get region-specific leaderboard.

**Path Parameters**:
- `region`: Region name (India, SEA, Europe, etc.)

**Example**:
```bash
curl http://localhost:8080/api/leaderboard/region/India?limit=10
```

### Anti-Cheat / Admin

**GET** `/api/admin/flagged-players`

Get all flagged/suspicious players.

**Response**:
```json
[
  {
    "playerId": "P003",
    "username": "P003",
    "matchId": "M002",
    "riskScore": 305.0,
    "reason": "Impossible kill count: 250; Score exceeds maximum: 99000; Perfect match: 250 kills, 0 deaths; Extremely high score/minute: 99000",
    "status": "FLAGGED"
  }
]
```

**Example**:
```bash
curl http://localhost:8080/api/admin/flagged-players
```

### Matchmaking

**GET** `/api/matchmaking/groups`

Get suggested matchmaking groups based on skill and region.

**Response**:
```json
[
  {
    "groupId": "uuid-here",
    "region": "India",
    "avgSkillRating": 1234.5,
    "avgPing": 0,
    "playerIds": ["P001", "P002", "P004", "P006", "P010"],
    "groupSize": 5
  }
]
```

**Example**:
```bash
curl http://localhost:8080/api/matchmaking/groups
```

### Health & Monitoring

**GET** `/actuator/health`

Application health check.

**GET** `/actuator/metrics`

Application metrics.

## 🎲 Leaderboard Logic

### Ranking Formula

Instead of single-match high scores, rankings use **cumulative event points**:

```
Event Points = Σ [(Score × 0.5) + (Kills × 10) + (Assists × 5) - (Deaths × 3)]
```

This rewards **consistency** over lucky single matches.

### Tie Breaker Rules

When two players have equal event points:
1. Higher total kills wins
2. If still tied, lower deaths wins
3. If still tied, earlier achievement time wins

### Exclusions

Players with status `FLAGGED` or `PENDING_REVIEW` are excluded from leaderboards.

##  Anti-Cheat Detection

### Three-Layer Detection System

#### Layer 1: Hard Rules (Risk Score: 100)
Detects impossible values:
- Kills > 50 per match
- Score > 100,000
- Negative match duration

#### Layer 2: Statistical Analysis (Risk Score: 30-50)
Detects abnormal patterns:
- Score 5x higher than average
- Kills 5x higher than average
- Perfect matches (20+ kills, 0 deaths)
- Extremely high score per minute (>5000)

#### Layer 3: Behavioral Analysis (Risk Score: 30)
Historical pattern detection:
- Sudden performance spikes (3x player average)
- Repeated suspicious patterns

### Risk Score Thresholds

- **≥100**: Automatically FLAGGED
- **≥80**: PENDING_REVIEW (human review required)
- **≥50**: WATCHLIST (monitored)
- **<50**: CLEAN

##  Matchmaking Algorithm

### Factors Considered

1. **Region**: Primary grouping (same region preferred)
2. **Skill Rating**: Players grouped within ±200 rating points
3. **Team Size**: Fixed at 5 players per group
4. **Device Type**: (Future enhancement)
5. **Ping**: (Future enhancement)

### Skill Rating Calculation

```
New Rating = Old Rating + (Performance Delta × K-Factor / 10)

Performance Delta = (Kills × 2) + Assists - (Deaths × 1.5)

K-Factor = max(10, 50 - matches_played)  // Decreases with experience
```

Rating is clamped between 0 and 3000.

##  Scaling Strategy

### Phase 1: 2,000 Players (Current)
- Single Spring Boot instance
- H2/PostgreSQL database
- In-memory caching
- Suitable for demo and small events

### Phase 2: 20,000 Players
**Enhancements needed**:
- Multiple application instances behind load balancer
- PostgreSQL with read replicas
- Redis for leaderboard caching
- Scheduled leaderboard snapshots

**Architecture**:
```
Load Balancer → [App Instance 1, App Instance 2, App Instance 3]
                      ↓
          PostgreSQL (Primary + Read Replicas)
                      ↓
                 Redis Cache
```

### Phase 3: 200,000+ Players
**Enhancements needed**:
- Event-driven architecture with Kafka
- Redis Cluster
- Kubernetes for orchestration
- Horizontal pod autoscaling
- Separate services for leaderboard, anti-cheat, matchmaking

**Architecture**:
```
API Gateway → [Match Service, Leaderboard Service, Anti-Cheat Service]
                      ↓
                  Kafka Topics
                      ↓
     [Leaderboard Consumer, Analytics Consumer, Anti-Cheat Consumer]
                      ↓
          [PostgreSQL Cluster, Redis Cluster]
```

##  Configuration

### Switch to PostgreSQL

Edit `application.properties`:

```properties
# Comment out H2
# spring.datasource.url=jdbc:h2:mem:gameops

# Add PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/gameops
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

### Add Redis Support

1. Add Redis dependency (already in pom.xml)
2. Configure Redis host:
```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

3. Implement Redis caching in LeaderboardService (future enhancement)

## 🧪 Testing

Run unit tests:
```bash
./mvnw test
```

##  Deployment

### Docker

Create `Dockerfile`:
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/GameOps-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

Build and run:
```bash
./mvnw clean package
docker build -t gameops:latest .
docker run -p 8080:8080 gameops:latest
```

### Docker Compose (with PostgreSQL)

Create `docker-compose.yml`:
```yaml
version: '3.8'
services:
  postgres:
    image: postgres:14
    environment:
      POSTGRES_DB: gameops
      POSTGRES_USER: gameops
      POSTGRES_PASSWORD: gameops123
    ports:
      - "5432:5432"
  
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/gameops
      SPRING_DATASOURCE_USERNAME: gameops
      SPRING_DATASOURCE_PASSWORD: gameops123
    depends_on:
      - postgres
```

## Key Design Decisions

### Why PostgreSQL?
- Strong consistency guarantees
- ACID transactions for match results
- Complex queries for leaderboards and analytics
- Mature ecosystem

### Why Redis for Leaderboards?
- Sorted Sets are perfect for rankings
- Sub-millisecond read latency
- Handles millions of reads
- Easy seasonal resets

### Why Event Points over High Score?
- Rewards consistency
- Reduces impact of lucky matches
- Encourages multiple match participation
- Fairer competition

### Why Three-Layer Anti-Cheat?
- Catches both obvious and subtle cheating
- Reduces false positives
- Allows human review for edge cases
- Scalable rule engine

##  Limitations & Future Improvements

### Current Limitations
- No real-time leaderboard updates (calculated on request)
- Basic skill rating algorithm (not ELO/Glicko)
- No ML-based anomaly detection
- No match replay system
- No player reputation scoring

### Planned Improvements
- Kafka for event streaming
- Redis leaderboard caching
- Advanced skill rating (Glicko-2)
- ML-based cheat detection
- Multi-region deployment
- WebSocket for real-time updates
- Player behavior analytics

##  Author

**Akshay Hole**  
Technology Stack: Java 21, Spring Boot, PostgreSQL, Redis, Docker

##  License

This project is for educational/assignment purposes.
