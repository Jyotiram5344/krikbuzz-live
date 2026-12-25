# KrikBuzz Quick Start Guide

## Option 1: Docker Compose (Recommended)

### Prerequisites
- Docker & Docker Compose

### Steps

1. **Clone/Setup the project**
```bash
cd krikbuzz-live
```

2. **Create environment file**
```bash
cp .env.example .env
```

3. **Start all services**
```bash
docker-compose up --build
```

4. **Access the application**
- Frontend: http://localhost
- Backend API: http://localhost:8080/api
- WebSocket: ws://localhost:8080/ws

5. **Demo credentials**
- Email: admin@krikbuzz.com
- Password: admin123

---

## Option 2: Local Development

### Backend Setup

**Prerequisites:**
- Java 21
- Maven 3.9+
- PostgreSQL 16
- Redis 7

**Steps:**

1. **Start PostgreSQL & Redis**
```bash
# Using Docker
docker run -d --name postgres -e POSTGRES_PASSWORD=krikbuzz_secure_password -p 5432:5432 postgres:16-alpine
docker run -d --name redis -p 6379:6379 redis:7-alpine
```

2. **Build and run backend**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend runs at http://localhost:8080

### Frontend Setup

**Prerequisites:**
- Node.js 18+
- npm or yarn

**Steps:**

1. **Install dependencies**
```bash
cd frontend
npm install
```

2. **Start dev server**
```bash
npm run dev
```

Frontend runs at http://localhost:5173

---

## Project Structure

```
krikbuzz-live/
├── backend/              # Spring Boot 3 (Java 21, Maven)
│   ├── src/main/        # Source code
│   ├── src/test/        # Unit tests
│   └── pom.xml         # Maven configuration
├── frontend/             # React + Vite + TypeScript + Tailwind
│   ├── src/            # React components & pages
│   ├── package.json    # Node dependencies
│   └── vite.config.ts  # Vite configuration
├── docker-compose.yml  # Orchestration
└── README.md          # Full documentation
```

---

## API Endpoints

### Authentication
- `POST /api/auth/signup` - Register user
- `POST /api/auth/login` - Get JWT token

### Matches
- `GET /api/matches` - List matches
- `GET /api/matches/{id}` - Get match details
- `GET /api/matches/{id}/scoreboard` - Live scoreboard
- `GET /api/matches/{id}/balls?since=0` - Ball feed with replay

### WebSocket
- `WS /ws?matchId=demo&since=0` - Live updates (balls, chat, predictions, leaderboard)

### Predictions
- `POST /api/matches/{id}/predictions` - Place prediction
- `GET /api/matches/{id}/predictions/leaderboard` - Fan rankings

### Chat
- `POST /api/matches/{id}/chat` - Send message (rate-limited, AI-moderated)
- `GET /api/matches/{id}/chat` - Recent messages

### AI
- `POST /api/matches/{id}/ask` - Ask match question (grounded, temp: 0.0)

### Admin
- `POST /api/matches/{id}/simulate` - Demo ball simulator

---

## Testing

### Backend Tests
```bash
cd backend
mvn test
mvn test -Dtest=ScoreboardMathTest
mvn test -Dtest=PredictionScoringTest
```

### Frontend Linting
```bash
cd frontend
npm run lint
npm run type-check
```

---

## Key Features Implemented

✅ **M1: Auth & Roles** - JWT + BCrypt + Role-based access
✅ **M2: Scoreboard Math** - Exact cricket math: runs, wickets, overs, RR
✅ **M3: WebSocket & Replay** - Gap-free reconnect, Redis pub/sub fan-out
✅ **M4: Predictions** - Buckets, locking, scoring (10/3/0 points)
✅ **M5: Chat** - Rate limiting (5/10s), AI moderation (422 on abuse)
✅ **M6: AI Commentary** - Async generation, grounded Ask with temp: 0.0
✅ **M7: Tests** - Scoreboard & prediction unit tests
✅ **G1: Redis Pub/Sub** - Multi-instance fan-out ready
✅ **G2: Innings Summary** - Placeholder for AI summary generation

---

## Demo Match

A "demo" match is created on startup and runs every 3 seconds with realistic ball generation:
- Realistic batters, bowlers, and deliveries
- Varied runs (dots, 1s, 2s, 3s, 4s, 6s)
- Extras (wides, no-balls)
- Wickets
- Commentary (async via LLM)

Watch balls update in real-time and place predictions!

---

## Deployment Checklist

- [ ] Set strong `JWT_SECRET` environment variable
- [ ] Configure LLM API keys (`GEMINI_API_KEY` or `GROQ_API_KEY`)
- [ ] Enable HTTPS with reverse proxy (nginx/caddy)
- [ ] Configure CORS to match frontend domain
- [ ] Set up database backups (PostgreSQL)
- [ ] Use managed PostgreSQL (AWS RDS, GCP Cloud SQL)
- [ ] Use managed Redis (AWS ElastiCache, GCP Memorystore)
- [ ] Enable monitoring and logging

---

## Troubleshooting

### Backend fails to start
- Check PostgreSQL is running: `psql -U krikbuzz -d krikbuzz`
- Check Redis is running: `redis-cli ping`
- Check port 8080 is free: `lsof -i :8080`

### WebSocket connection fails
- Verify backend is running: `curl http://localhost:8080/api/health`
- Check CORS configuration in `SecurityConfig.java`
- Browser console for detailed error messages

### Frontend won't load
- Check port 5173 is free: `lsof -i :5173`
- Clear node_modules and reinstall: `rm -rf node_modules && npm install`
- Check frontend is proxying correctly to backend

### Docker container issues
- Clear dangling images: `docker system prune -a`
- Rebuild with no cache: `docker-compose up --build --no-cache`
- Check container logs: `docker-compose logs backend`

---

## Support

For issues or questions, refer to the main README.md or check implementation in:
- Backend: `backend/src/main/java/com/krikbuzz/`
- Frontend: `frontend/src/`

---

**Happy live-streaming with KrikBuzz!** 🏏
