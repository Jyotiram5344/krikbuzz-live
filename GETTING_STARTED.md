# 🚀 Getting Started with KrikBuzz

**Welcome!** This guide will get you up and running in 5 minutes.

---

## ⚡ Quick Start (5 minutes)

### Prerequisites
- Docker & Docker Compose installed
- Or: Java 21, Maven, Node.js 18, PostgreSQL, Redis

### Step 1: Clone & Setup
```bash
cd c:\Users\jyoti\Desktop\krikbuzz-live
cp .env.example .env
```

### Step 2: Start Services
```bash
docker-compose up --build
```

**Output should show:**
- ✅ postgres healthy
- ✅ redis healthy
- ✅ backend healthy
- ✅ frontend ready

### Step 3: Access Application
- **Frontend**: http://localhost
- **Backend API**: http://localhost:8080/api
- **WebSocket**: ws://localhost:8080/ws

### Step 4: Login
```
Email: admin@krikbuzz.com
Password: admin123
```

**Done!** 🎉 Watch live cricket matches with predictions, chat, and AI commentary.

---

## 📱 What You Can Do

1. **Watch Live Matches** - Real-time scoreboard with ball-by-ball updates
2. **Place Predictions** - Predict runs in each over (0-5, 6-10, 11+)
3. **Join Chat** - Real-time fan chat (rate-limited & AI-moderated)
4. **Ask Questions** - Ask the match AI questions about stats
5. **See Leaderboard** - Live fan rankings based on prediction accuracy

---

## 🛠 Development Mode

### Backend Only
```bash
cd backend

# Install dependencies & build
mvn clean install

# Run
mvn spring-boot:run

# Or run tests
mvn test
```

Backend runs at: http://localhost:8080/api

### Frontend Only
```bash
cd frontend

# Install dependencies
npm install

# Start dev server
npm run dev
```

Frontend runs at: http://localhost:5173

**Note**: Dev mode proxies `/api` to backend at `http://localhost:8080`

---

## 🧪 Testing

### Run All Backend Tests
```bash
cd backend
mvn test
```

### Run Specific Tests
```bash
# Scoreboard math tests
mvn test -Dtest=ScoreboardMathTest

# Prediction scoring tests
mvn test -Dtest=PredictionScoringTest
```

### Frontend Checks
```bash
cd frontend

# Type checking
npm run type-check

# Linting
npm run lint
```

---

## 📚 Documentation

| File | Purpose |
|------|---------|
| `README.md` | Complete architecture & API reference |
| `QUICKSTART.md` | Detailed setup guide |
| `BUILD_SUMMARY.md` | Project overview |
| `IMPLEMENTATION_CHECKLIST.md` | Requirements verification |
| `Makefile` | Common commands |

---

## 🗂 Project Structure

```
krikbuzz-live/
├── backend/              Spring Boot 3 REST API + WebSocket
├── frontend/             React + Vite + TypeScript
├── docker-compose.yml    Full stack orchestration
├── README.md            Architecture overview
├── QUICKSTART.md        Setup guide
└── Makefile            Common commands
```

---

## 🔧 Common Commands

### Using Docker Compose
```bash
# Start all services
docker-compose up -d

# Stop all services
docker-compose down

# View logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f backend
```

### Using Makefile
```bash
make help           # Show all commands
make up             # Start services
make down           # Stop services
make logs           # View logs
make test-backend   # Run backend tests
make dev-backend    # Run backend locally
make dev-frontend   # Run frontend locally
```

---

## 🌐 API Examples

### Signup
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email": "fan@example.com",
    "password": "password123",
    "name": "Cricket Fan"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@krikbuzz.com",
    "password": "admin123"
  }'
```

### Get Scoreboard
```bash
curl http://localhost:8080/api/matches/demo/scoreboard
```

### Place Prediction
```bash
curl -X POST http://localhost:8080/api/matches/demo/predictions \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "innings": 1,
    "overNumber": 5,
    "bucket": "6-10"
  }'
```

### Send Chat Message
```bash
curl -X POST http://localhost:8080/api/matches/demo/chat \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "John",
    "text": "Great match!"
  }'
```

---

## 🐛 Troubleshooting

### Services won't start
```bash
# Check Docker is running
docker ps

# View service logs
docker-compose logs

# Try full rebuild
docker-compose down -v
docker-compose up --build --no-cache
```

### Backend connection fails
```bash
# Check port 8080 is free
netstat -an | grep 8080

# Check database
docker exec krikbuzz-postgres psql -U krikbuzz -d krikbuzz -c "SELECT 1"

# Check Redis
docker exec krikbuzz-redis redis-cli ping
```

### Frontend won't load
```bash
# Clear browser cache
# Check frontend logs
docker-compose logs frontend

# Try rebuilding frontend only
docker-compose build frontend
```

---

## 📊 Database Schema Overview

### Key Tables
- `users` - Fan & admin accounts
- `matches` - Cricket matches (demo auto-created)
- `balls` - Individual deliveries (auto-generated every 3s)
- `predictions` - Fan predictions (10/3/0 points)
- `chat_messages` - Fan messages (rate-limited)

**All tables auto-created** via Flyway migrations on startup.

---

## 🎮 Demo Match

A "demo" match auto-creates on startup and runs continuously:
- **New ball every 3 seconds**
- **Realistic stats**: batters, bowlers, runs, wickets
- **Real-time broadcast** via WebSocket
- **Place predictions** to test the system
- **Chat & leaderboard** update live

Just log in and start watching!

---

## 🚀 Next Steps

1. ✅ **Start the application** (see Quick Start above)
2. ✅ **Login** with admin credentials
3. ✅ **Watch the demo match** - balls update every 3s
4. ✅ **Place a prediction** - predict next over's runs
5. ✅ **Join the chat** - message other fans
6. ✅ **Ask questions** - ask the AI about stats
7. ✅ **Check leaderboard** - see fan rankings

---

## 📖 Learn More

- **Architecture**: See `README.md`
- **Setup Details**: See `QUICKSTART.md`
- **API Docs**: Check `README.md` → "API Contract" section
- **Implementation**: See `IMPLEMENTATION_CHECKLIST.md`

---

## 💡 Tips

- 📱 **Mobile first**: UI is optimized for mobile with tabs
- 🎨 **Dark mode**: Cricket-themed dark UI with gold accents
- ⚡ **Real-time**: All updates via WebSocket (not polling)
- 🔐 **Secure**: JWT auth + rate limiting + AI moderation
- ♿ **Accessible**: WCAG compliant with aria-live

---

## 🆘 Support

**Having issues?**

1. Check the logs: `docker-compose logs`
2. Read `QUICKSTART.md` for detailed setup
3. Review `README.md` → "Troubleshooting" section
4. Check `IMPLEMENTATION_CHECKLIST.md` for feature details

---

## ✨ Enjoy!

You're now ready to explore live cricket streaming with **KrikBuzz**.

Watch predictions unfold, chat with fans, and experience AI-powered cricket commentary in real-time!

🏏 **Happy cricket streaming!** 🏏

---

**Next**: [Read README.md](README.md) for full architecture details.
