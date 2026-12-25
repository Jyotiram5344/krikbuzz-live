# KrikBuzz - Live Cricket Streaming Platform

A real-time cricket match streaming platform with live scoreboard, fan predictions, AI commentary, and interactive chat.

## Architecture

- **Backend**: Spring Boot 3 (Java 21, Maven)
- **Frontend**: React + Vite + TypeScript + Tailwind CSS
- **Database**: PostgreSQL with Flyway migrations
- **Cache & Pub/Sub**: Redis
- **WebSocket**: Native Spring WebSocket with Redis fan-out
- **AI**: Gemini/Groq LLM integration with zero-hallucination grounding

## Project Structure

```
krikbuzz-live/
├── docker-compose.yml
├── .env.example
├── backend/                    # Spring Boot 3
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   ├── resources/
│       │   │   ├── application.yml
│       │   │   └── db/migration/
│       │   └── java/com/krikbuzz/
│       └── test/java/com/krikbuzz/
└── frontend/                   # React + Vite
    ├── package.json
    ├── vite.config.ts
    └── src/
```

## Quick Start

### Prerequisites
- Docker & Docker Compose
- Java 21 (for local development)
- Node.js 18+ (for local frontend development)

### With Docker
```bash
# Copy environment file
cp .env.example .env

# Start all services
docker-compose up --build

# Services will be available at:
# - Frontend: http://localhost
# - Backend API: http://localhost:8080
# - WebSocket: ws://localhost:8080/ws
```

### Local Development

#### Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

#### Frontend
```bash
cd frontend
npm install
npm run dev
```

## API Contract

### Authentication (M1)
- `POST /api/auth/signup` - Register new user
- `POST /api/auth/login` - Get JWT token

### Matches (M2)
- `GET /api/matches` - List all matches
- `GET /api/matches/{id}/balls?since=0` - Get balls with optional replay
- `GET /api/matches/{id}/scoreboard` - Live scoreboard

### WebSocket (M3)
- `WS /ws?matchId=demo&since=0` - Live ball feed with replay + commentary + chat + leaderboard

### Predictions (M4)
- `POST /api/matches/{id}/predictions` - Place prediction
- `GET /api/matches/{id}/leaderboard` - Fan leaderboard

### Chat (M5)
- `POST /api/matches/{id}/chat` - Send message (rate-limited, AI-moderated)

### AI (M6)
- `POST /api/matches/{id}/ask` - Ask match question (grounded in stats, temp: 0.0)
- Async ball commentary (generates once, fans out 100k times)

### Admin
- `POST /api/matches/{id}/simulate` - Demo ball simulator (admin only)

## Key Features

### M1: Auth & Roles
- BCrypt password hashing
- JWT tokens with user metadata
- Role-based access control (fan, admin)
- Stateless security filters

### M2: Exact Cricket Math
- Deterministic scoreboard: runs, wickets, overs, run-rate
- Legal ball tracking (excluding wides/no-balls)
- Over calculations: (legalBalls / 6) + "." + (legalBalls % 6)

### M3: WebSocket Fan-Out & Gap-Free Replay
- Stateless clients send `?since=lastSeq` on reconnect
- Server queries missed balls from Postgres
- Live balls deduped and promoted to broadcast
- Redis Pub/Sub for multi-instance fan-out
- 100k concurrent clients with pre-serialized JSON

### M4: Predictions & Leaderboard
- Bucket-based predictions (0-5, 6-10, 11+ runs)
- Locking: prevent predictions after over starts
- Scoring: 10 points (exact), 3 points (±1 bucket), 0 points (miss)
- Real-time leaderboard broadcast

### M5: Fan Chat
- Rate limiting: 5 messages per 10 seconds
- AI moderation: returns 422 on detected abuse
- Sliding window enforcement via Redis

### M6: Grounded AI
- Commentary: non-blocking @Async generation, fans out via WS patch
- Ask the Match: SQL aggregates (batter/bowler stats, phases, partnerships) + zero hallucination prompt
- Temperature: 0.0, semantic caching, refusal strings

### G1: Redis Pub/Sub
- Multi-instance WebSocket scaling
- Pre-serialized JSON broadcast per ball
- ConcurrentWebSocketSessionDecorator for thread safety

### G2: Innings Summary
- AI-generated highlights at innings end
- Facts-based generation from match aggregates

## Database Schema

See `backend/src/main/resources/db/migration/V1__init_schema.sql`

### Key Tables
- `users`: fan & admin accounts
- `matches`: match metadata + atomic `next_seq` counter
- `balls`: individual deliveries with sequence ordering
- `predictions`: user predictions with locking
- `chat_messages`: fan chat history

## Walkthrough Answers

### How does a reconnecting fan get missed balls?
The client tracks `lastSeq` and sends `?since=<lastSeq>` on WebSocket reconnect. The server queries `SELECT * FROM balls WHERE match_id = ? AND seq > ? ORDER BY seq ASC`, streams missed balls while buffering concurrent live balls, deduplicates by seq, and promotes the socket to live fan-out.

### How do you stop the AI from inventing stats?
All numerical aggregations (top scorer, strike rate, economy, phase runs) are computed deterministically in Postgres/Java before calling the LLM. The prompt uses temperature: 0, forbids external knowledge, and enforces a refusal string when the requested fact isn't in the computed JSON.

### What breaks first at 100,000 fans?
1. Single-node WebSocket: runs out of OS sockets/memory. Fix: horizontal gateways behind Redis Pub/Sub.
2. Database read storms on reconnect: 10k users reconnect simultaneously. Fix: cache recent balls (last 300) in Redis or in-memory ring buffer.
3. LLM rate limits: invoke once per ball, not per user. Add semantic caching & rate limiting on /ask.

## Test Logins

- **Admin:** `admin@krikbuzz.com` / `admin123` (can trigger `POST /api/matches/{id}/simulate`)
- **Fan:** Sign up via the **Login / Sign Up** modal or `POST /api/auth/signup` (assigned `ROLE_FAN`)

## Feature Status

| Requirement | Status | Notes |
|---|---|---|
| M1 Auth & roles | Done | JWT Bearer auth, BCrypt, `ROLE_FAN` / `ROLE_ADMIN` enforced on server (`401`/`403`) |
| M2 Live feed & simulator | Done | Legal-ball over math, 3s looping `demo` simulator, strictly increasing `seq` |
| M3 Realtime & reconnect replay | Done | WebSocket `/ws?matchId=<id>&since=<seq>`, `liveBuffer` gap-free replay, `< 1s` fan-out |
| M4 Predictions & leaderboard | Done | Accepts `{innings, over, bucket}`, locks started/completed overs (`409`), scores `10`/`3`/`0` |
| M5 Fan chat | Done | Realtime broadcast, 5 msgs / 10s rate limit (`429`), AI + keyword moderation (`422`) |
| M6 Grounded AI | Done | Async 1-line commentary + zero-hallucination Ask the Match (Groq/Gemini + fallback) |
| M7 Product quality | Done | Responsive mobile tabs, loading/empty/error states, ARIA labels |
| G1 Redis Pub/Sub scaling | Wired | Works with Redis in multi-instance mode; graceful local fallback when Redis is absent |
| G2 AI innings summary | Partial | Backend summary helper added; persistence/UI display pending |
| Bonus (Push / Offline PWA / Voice) | Pending | Planned next |

## AI Usage Log

- **Runtime AI (Groq / Gemini)**: Used in `LlmClient`, `CommentaryService`, `AskMatchService`, and `ModerationService` for ball commentary, grounded Q&A (`temperature: 0.0`), and chat moderation.
- **Development assistance**: AI coding tools were used to scaffold, debug Spring Boot configuration/bean issues, harden contract compliance, and review deployment readiness.

## Architecture Docs

See [ARCHITECTURE.md](ARCHITECTURE.md) for the system diagram, data model, replay protocol, AI grounding approach, trade-offs, and 100k-fan scaling analysis.

## Testing

### Contract Tests
```bash
cd backend
mvn test -Dtest=ContractApiTest
```

### Unit Tests
```bash
mvn test -Dtest=ScoreboardMathTest
mvn test -Dtest=PredictionScoringTest
```

## Development Roadmap

1. **M1**: Auth & Roles + JWT
2. **M2**: Scoreboard math + demo simulator
3. **M3**: WebSocket replay + Redis fan-out
4. **M4**: Predictions + locking + leaderboard
5. **M5**: Chat + rate limiting + AI moderation
6. **M6**: Async commentary + grounded Ask
7. **M7**: Contract tests + mobile UI/a11y
8. **G1**: Redis Pub/Sub multi-instance
9. **G2**: Innings summary generation

## Deployment

### Production Checklist
- [ ] Set strong `JWT_SECRET` in environment
- [ ] Configure `GEMINI_API_KEY` or `GROQ_API_KEY`
- [ ] Enable HTTPS (reverse proxy: nginx/caddy)
- [ ] Configure CORS to match frontend domain
- [ ] Set up database backups (Postgres)
- [ ] Monitor WebSocket connections (Redis MONITOR)
- [ ] Rate limit LLM calls (semantic caching)
- [ ] Use managed PostgreSQL (AWS RDS, GCP Cloud SQL)
- [ ] Use managed Redis (AWS ElastiCache, GCP Memorystore)

## Troubleshooting

### WebSocket connection fails
- Check backend health: `curl http://localhost:8080/api/health`
- Verify Redis is running: `redis-cli ping`
- Check CORS configuration in `SecurityConfig.java`

### Predictions not scoring
- Verify balls are being created with `is_legal = true/false` correctly
- Check `over_number` is 0-indexed consistently
- Inspect `PredictionService.scoreOverPredictions()` logic

### LLM responses are hallucinating
- Verify `temperature: 0.0` in `LlmClient.java`
- Confirm SQL aggregates are computed before LLM call
- Check prompt includes refusal string for unknown queries

## License

Proprietary - KrikBuzz
