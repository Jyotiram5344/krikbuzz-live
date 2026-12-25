# Architecture — KrikBuzz Live

KrikBuzz Live is a real-time cricket match centre featuring a live ball simulator, gap-free WebSocket replay, over predictions with live leaderboard, moderated fan chat, and grounded AI commentary/Q&A.

## High-Level System Diagram

```mermaid
flowchart LR
    subgraph Client["React + Vite Web Client"]
        UI["Scoreboard / BallFeed / Predictions / Chat / Ask"]
        WSClient["useMatchSocket (?since=lastSeq)"]
    end

    subgraph Backend["Spring Boot 3 Backend (Java 21)"]
        API["REST Controllers (Auth, Matches, Predictions, Chat, Ask)"]
        Sim["BallSimulatorService (3s loop, legal-ball math)"]
        WS["MatchWebSocketHandler + SessionRegistry"]
        Pred["PredictionService (lock & score)"]
        Chat["ChatService (RateLimit + AI Moderation)"]
        AI["LlmClient + CommentaryService + AskMatchService"]
    end

    subgraph Infra["Persistence & Scaling"]
        PG[("PostgreSQL (Neon / Flyway)")]
        Redis[("Redis Pub/Sub & Rate Limit")]
        LLM["Groq / Gemini API"]
    end

    UI -->|HTTPS REST + Bearer JWT| API
    WSClient <-->|WSS /ws?matchId=demo&since=seq| WS
    API --> PG
    Sim --> PG
    Sim -->|Publish| Redis
    Redis -->|Fan-out| WS
    Sim -.->|Local fallback if Redis offline| WS
    Sim --> Pred
    Sim -->|@Async non-blocking| AI
    Chat --> Redis
    Chat --> AI
    Chat --> WS
    AI -->|temperature: 0.0| LLM
    WS -->|Replay seq > since| PG
```

## Data Model (PostgreSQL via Flyway)

Schema is defined in `backend/src/main/resources/db/migration/V1__init_schema.sql`:

| Table | Purpose | Key Constraints / Indexes |
|---|---|---|
| `users` | Fan and admin accounts (`ROLE_FAN`, `ROLE_ADMIN`) | `UNIQUE(email)`, `idx_users_email` |
| `matches` | Match metadata, `current_innings`, `next_seq`, `overs_limit` | `PK(id)`, `CHECK(status IN ('LIVE','COMPLETED','SCHEDULED'))` |
| `balls` | Sequenced deliveries with `runs_off_bat`, `extras`, `is_legal`, `is_wicket`, `commentary` | `UNIQUE(match_id, seq)`, `idx_balls_match_seq`, `idx_balls_match_innings_over` |
| `predictions` | User run-bucket predictions per over | `UNIQUE(match_id, user_id, innings, over_number)`, `CHECK(bucket IN ('0-5','6-10','11+'))` |
| `chat_messages` | Moderated fan chat history | `idx_chat_match_created` |
| `innings_summaries` | Stored AI innings summaries (G2) | `UNIQUE(match_id, innings)` |

## Gap-Free WebSocket Reconnect Replay

1. The browser tracks the highest received `seq` in memory and `sessionStorage` (`lastSeq_<matchId>`).
2. On connect or reconnect, the client opens `/ws?matchId=<id>&since=<lastSeq>`.
3. The server creates a `liveBuffer` queue for the session and registers it in `SessionRegistry.pendingSessions`.
4. Missed deliveries are queried from PostgreSQL (`WHERE match_id = ? AND seq > ? ORDER BY seq ASC`) and sent in order.
5. While replay runs, `broadcastBall` pushes any concurrent live ball into each pending session's `liveBuffer`.
6. Once replay finishes, the server drains `liveBuffer`, drops duplicates (`seq <= lastSentSeq`), stores `lastSeq`, and promotes the session into `liveSessions`.
7. Subsequent live balls are broadcast with a pre-serialized envelope `{"type":"ball","seq":<int>,"matchId":"<id>","data":{...}}`.

## Grounded AI Design (Zero-Hallucination)

- **Commentary (`CommentaryService`)**: Runs on `@Async("asyncExecutor")` so LLM latency never blocks ball persistence or WebSocket fan-out. Commentary is pushed as a `{"type":"commentary","seq":...,"commentary":...}` patch after saving to PostgreSQL.
- **Ask the Match (`AskMatchService`)**: Computes exact aggregates (total runs, wickets, legal balls, overs, run rate, batter runs excluding wides, strike rate, bowler wickets/economy) in Java from stored `balls`, serializes clean JSON with Jackson, and calls the LLM with `temperature: 0.0` and a strict refusal prompt (`"I don't have that information in the match data."`). If LLM providers are unavailable, a deterministic fallback answers core stats queries directly from the same computed facts and refuses everything else.
- **Chat Moderation (`ModerationService`)**: Runs a fast regex/keyword guardrail followed by LLM `ALLOW`/`BLOCK` classification, returning HTTP `422` on violations.

## Key Trade-Offs

- **Redis Pub/Sub with local fallback**: Production multi-instance scaling uses Redis Pub/Sub (G1). On single-instance free hosting without Redis, `BallSimulatorService` falls back to direct local WebSocket broadcast and `RateLimitService` falls back to an in-memory per-user sliding window (5 messages / 10s).
- **HTTP polling fallback on the frontend**: `MatchCentre` polls `/balls` and `/scoreboard` every 4s in addition to WebSocket events, keeping the UI resilient to dropped proxy connections or free-tier hiccups.
- **Zero-dependency `.env` loader (`EnvConfig`)**: Avoids fragile third-party dotenv artifacts and gives OS/Render environment variables higher priority than `.env`.

## What Breaks First at 100,000 Concurrent Fans?

1. **Single-node WebSocket memory & file descriptors**: One JVM cannot comfortably hold 100k TLS WebSocket connections. Mitigation: horizontal WebSocket gateway nodes behind a load balancer fanning out through Redis Pub/Sub (or NATS/Kafka).
2. **Reconnect replay read storms on PostgreSQL**: If 10k fans reconnect simultaneously after a blip, querying PostgreSQL per socket saturates DB connections. Mitigation: cache the last 300 balls per match in Redis / in-memory ring buffer so replays hit memory instead of Postgres.
3. **LLM rate limits & cost**: Never call the LLM per viewer — commentary is generated once per ball and broadcast to all viewers, while `/ask` should add per-user rate limiting and question/stats-version caching.
4. **Broadcast serialization & slow clients**: Serialize each ball JSON once per match and send asynchronously using bounded queues (`ConcurrentWebSocketSessionDecorator`) so slow mobile clients don't stall fan-out for everyone else.
