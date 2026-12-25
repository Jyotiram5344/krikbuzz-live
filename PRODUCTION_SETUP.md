# KrikBuzz - Production Setup Guide

## ✅ Configuration Complete

Your `.env` file has been created with:
- **Neon PostgreSQL** (production database)
- **Local Redis** (for caching & pub/sub)
- **Gemini & Groq API Keys** (for AI features)
- **JWT Secret** (for authentication)

---

## 🚀 Quick Start

### Step 1: Verify `.env` File
```bash
cat .env
```

You should see:
- Neon PostgreSQL connection: `your-postgres-host.example.com`
- Redis: `redis` (Docker service)
- API Keys configured

### Step 2: Start Services
```bash
docker-compose up --build
```

**Services will start in this order:**
1. ✅ Redis container (local caching)
2. ✅ Backend (connects to Neon database)
3. ✅ Frontend (Nginx on port 80)

### Step 3: Verify Connection
```bash
# Backend health check
curl http://localhost:8080/api/health

# Should return: {"status":"ok"}
```

### Step 4: Access Application
- **Frontend**: http://localhost
- **API**: http://localhost:8080/api
- **WebSocket**: ws://localhost:8080/ws

---

## 🔐 Security Notes

### ⚠️ Important: Credentials in Production

**DO NOT commit `.env` to git!** It contains:
- ✅ Already in `.gitignore`
- Database password
- API keys

### For Production Deployment

1. **Never hardcode credentials** - Use environment variables
2. **Rotate API keys regularly**
   - Gemini: https://aistudio.google.com
   - Groq: https://console.groq.com
3. **Change JWT_SECRET** - Use a strong random key
   ```bash
   openssl rand -base64 32
   ```
4. **Enable HTTPS** - Use reverse proxy (nginx/caddy)
5. **Database backup** - Set up automated backups in Neon

---

## 🗄️ Database Setup

### Neon PostgreSQL Details
```
Host: your-postgres-host.example.com
Port: 5432
Database: neondb
Username: neondb_owner
Password: your_db_password_here
```

### Flyway Migrations
Migrations run **automatically** on backend startup:
- Schema: `V1__init_schema.sql`
- Tables: users, matches, balls, predictions, chat_messages, innings_summaries
- Admin user: `admin@krikbuzz.com` / `admin123` (BCrypt hashed)
- Demo match: `id=demo` (auto-created)

### Verify Database Connection
```bash
# From your machine (if psql installed)
psql -h your-postgres-host.example.com \
     -U neondb_owner \
     -d neondb \
     -c "SELECT 1;"
```

---

## 🤖 AI Features

### Gemini API
```
API Key: your_gemini_api_key_here
Used for: Ball commentary, match Q&A
```

**Setup**: Already configured in `.env`

### Groq API
```
API Key: your_groq_api_key_here
Used for: Ball commentary (fallback), match Q&A
```

**Setup**: Already configured in `.env`

---

## 📊 Redis Setup

### Local Redis (Docker)
```
Host: redis
Port: 6379
Used for:
  - Session caching
  - Rate limiting (chat: 5/10s)
  - Pub/sub (WebSocket fan-out)
  - Ball broadcast
```

**No password required** (internal Docker network)

---

## 🧪 Testing Configuration

### Backend Tests
```bash
cd backend
mvn test

# Specific tests
mvn test -Dtest=ScoreboardMathTest
mvn test -Dtest=PredictionScoringTest
```

Tests use **in-memory database** (not Neon):
- Runs against H2 (see `application-test.properties` if needed)

---

## 🐛 Troubleshooting

### Backend can't connect to Neon
```bash
# Check if Neon host is reachable
ping your-postgres-host.example.com

# Check backend logs
docker-compose logs backend

# Common issues:
# - IP not whitelisted in Neon (check firewall)
# - Wrong credentials in .env
# - Network connectivity issue
```

### Redis not connecting
```bash
# Check Redis is running
docker-compose ps

# Should show: redis ... Up

# If not, restart
docker-compose restart redis
```

### Migrations not running
```bash
# Check backend logs for Flyway errors
docker-compose logs backend | grep -i flyway

# If tables already exist, Flyway skips them
# To force reset (WARNING: deletes data):
docker-compose down -v
docker-compose up --build
```

---

## 📈 Performance Tips

### Database
- ✅ Neon pooler (connection pooling)
- ✅ Indexes on frequently queried columns
- ✅ Consider read replicas for scale

### Redis
- ✅ Pub/sub for fan-out (not pulling)
- ✅ Sliding window rate limiting
- ✅ Session caching

### Backend
- ✅ @Async for commentary (non-blocking)
- ✅ Thread pool: 10-50 threads
- ✅ Atomic seq counter (UPDATE ... SET next_seq = next_seq + 1)

### Frontend
- ✅ Code splitting with Vite
- ✅ WebSocket reconnect with exponential backoff
- ✅ SessionStorage for lastSeq tracking

---

## 🔄 Environment Variables Reference

| Variable | Value | Purpose |
|----------|-------|---------|
| `DB_HOST` | Neon endpoint | Database host |
| `DB_PORT` | 5432 | Database port |
| `DB_NAME` | neondb | Database name |
| `DB_USER` | neondb_owner | Database user |
| `DB_PASSWORD` | (secret) | Database password |
| `REDIS_HOST` | redis | Redis host |
| `REDIS_PORT` | 6379 | Redis port |
| `JWT_SECRET` | (secret) | Token signing key |
| `GEMINI_API_KEY` | (secret) | AI commentary |
| `GROQ_API_KEY` | (secret) | AI fallback |
| `SERVER_PORT` | 8080 | Backend port |
| `FRONTEND_URL` | http://localhost:5173 | Frontend origin |
| `LOGGING_LEVEL` | INFO | Log verbosity |

---

## 🚢 Deployment Checklist

- [ ] `.env` file created with credentials
- [ ] `docker-compose.yml` updated for Neon
- [ ] Neon database credentials verified
- [ ] API keys configured (Gemini, Groq)
- [ ] JWT_SECRET changed from default
- [ ] Redis service healthy
- [ ] Backend connects to Neon
- [ ] Flyway migrations completed
- [ ] Admin user created
- [ ] Demo match created
- [ ] Health endpoint responds
- [ ] WebSocket connects
- [ ] Frontend loads at http://localhost

---

## 🎯 Next Steps

1. **Start the application**:
   ```bash
   docker-compose up --build
   ```

2. **Login with demo account**:
   ```
   Email: admin@krikbuzz.com
   Password: admin123
   ```

3. **Watch demo match** - balls update every 3 seconds

4. **Monitor logs**:
   ```bash
   docker-compose logs -f backend
   ```

5. **Stop services**:
   ```bash
   docker-compose down
   ```

---

## 📞 Support

**Services running?** Check logs:
```bash
docker-compose logs backend    # Backend logs
docker-compose logs frontend   # Frontend logs
docker-compose logs redis      # Redis logs
```

**Database issues?** Test connection:
```bash
# If psql installed locally
psql -h your-postgres-host.example.com \
     -U neondb_owner -d neondb -c "SELECT 1;"
```

**API issues?** Check health:
```bash
curl http://localhost:8080/api/health
```

---

## 🎉 Configuration Complete!

Your KrikBuzz project is now:
- ✅ Configured with production database (Neon)
- ✅ AI features enabled (Gemini + Groq)
- ✅ Ready to deploy
- ✅ Ready to run with `docker-compose up --build`

**Let's go!** 🏏
