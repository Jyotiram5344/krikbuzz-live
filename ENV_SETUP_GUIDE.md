# Environment Setup Guide

## ✅ Your Configuration

Your `.env` file has been created with the following credentials:

### Database Connection
```
DB_HOST=your-postgres-host.example.com
DB_PORT=5432
DB_NAME=neondb
DB_USER=neondb_owner
DB_PASSWORD=your_db_password_here
```

### Redis (Local/Docker)
```
REDIS_HOST=redis
REDIS_PORT=6379
```

### API Keys
```
GEMINI_API_KEY=your_gemini_api_key_here
GROQ_API_KEY=your_groq_api_key_here
```

### JWT & Server
```
JWT_SECRET=krikbuzz_jwt_secret_2024_production_key_change_me_in_production
SERVER_PORT=8080
FRONTEND_URL=http://localhost:5173
LOGGING_LEVEL=INFO
```

---

## 🚀 Starting the Project

### Method 1: Docker Compose (Recommended)

```bash
# Navigate to project
cd c:\Users\jyoti\Desktop\krikbuzz-live

# Verify .env exists
ls .env

# Start all services
docker-compose up --build
```

**Expected output:**
```
krikbuzz-redis is healthy
krikbuzz-backend | Started KrikbuzzApplication in X seconds
krikbuzz-frontend is running
```

**Services will be available at:**
- Frontend: http://localhost
- Backend API: http://localhost:8080/api
- WebSocket: ws://localhost:8080/ws

### Method 2: Local Development (Backend + Frontend Separate)

#### Terminal 1: Backend
```bash
cd backend

# Build
mvn clean install

# Run
mvn spring-boot:run
```

Backend will start at: http://localhost:8080

#### Terminal 2: Frontend (requires Node.js 18+)
```bash
cd frontend

# Install dependencies
npm install

# Start dev server
npm run dev
```

Frontend will start at: http://localhost:5173

---

## 🔐 Database Connection Details

### Neon PostgreSQL (Production)
```
Endpoint: your-postgres-host.example.com
Database: neondb
Username: neondb_owner
Password: your_db_password_here
```

### Test Connection (Optional)
If you have PostgreSQL client installed:
```bash
psql -h your-postgres-host.example.com \
     -U neondb_owner \
     -d neondb \
     -c "SELECT NOW();"
```

### Flyway Migrations
Migrations run **automatically** when backend starts:
- Schema creation
- Table setup
- Admin user creation
- Demo match creation

---

## 🤖 AI Features Setup

### Gemini API
```
API Key: your_gemini_api_key_here
```

**Used for:**
- Ball commentary generation
- Match Q&A responses
- Grounded fact checking

**Status:** ✅ Already configured in `.env`

### Groq API
```
API Key: your_groq_api_key_here
```

**Used for:**
- Fallback commentary
- Alternative Q&A processing

**Status:** ✅ Already configured in `.env`

---

## 📋 Verification Checklist

Before starting, verify:

```bash
# ✅ Check .env file exists
ls -la .env

# ✅ Check Docker is running
docker ps

# ✅ Check required files exist
ls backend/pom.xml
ls frontend/package.json
ls docker-compose.yml

# ✅ Check Docker Compose syntax
docker-compose config

# ✅ Check images are available
docker images | grep postgres
docker images | grep redis
```

---

## 🎮 Demo Access

Once running, login with:

```
Email: admin@krikbuzz.com
Password: admin123
```

**Demo features:**
- ✅ Auto-generated demo match
- ✅ New ball every 3 seconds
- ✅ Realistic cricket data
- ✅ Make predictions
- ✅ Chat with other fans
- ✅ Ask AI about match stats
- ✅ See live leaderboard

---

## 🔄 Environment Variables Explained

| Variable | Value | Purpose |
|----------|-------|---------|
| `DB_HOST` | Neon endpoint | PostgreSQL host |
| `DB_PORT` | 5432 | PostgreSQL port |
| `DB_NAME` | neondb | Database name |
| `DB_USER` | neondb_owner | DB username |
| `DB_PASSWORD` | (secret) | DB password |
| `REDIS_HOST` | redis | Redis host (Docker) |
| `REDIS_PORT` | 6379 | Redis port |
| `JWT_SECRET` | (secret) | Token signing |
| `GEMINI_API_KEY` | (secret) | Google AI API |
| `GROQ_API_KEY` | (secret) | Groq AI API |
| `SERVER_PORT` | 8080 | Backend port |
| `FRONTEND_URL` | http://localhost:5173 | Frontend origin |
| `LOGGING_LEVEL` | INFO | Log verbosity |

---

## 🛠 Docker Compose Services

### Services Running:
```
1. redis
   - Image: redis:7-alpine
   - Port: 6379 (internal only)
   - Volume: redis_data persistence

2. backend
   - Build: Dockerfile from backend/
   - Port: 8080
   - Depends on: redis (healthy)
   - Database: Neon PostgreSQL (external)

3. frontend
   - Build: Dockerfile from frontend/
   - Port: 80 (Nginx)
   - Depends on: backend (healthy)
```

---

## 🧪 Testing the Setup

### 1. Health Check
```bash
curl http://localhost:8080/api/health
# Expected: {"status":"ok"}
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@krikbuzz.com",
    "password": "admin123"
  }'
# Returns: JWT token + user data
```

### 3. Get Matches
```bash
curl http://localhost:8080/api/matches
# Returns: List of matches including "demo"
```

### 4. WebSocket Test
Open browser console and:
```javascript
const ws = new WebSocket('ws://localhost:8080/ws?matchId=demo&since=0');
ws.onmessage = (e) => console.log(JSON.parse(e.data));
ws.onopen = () => console.log('Connected');
```

---

## 🐛 Troubleshooting

### Services won't start
```bash
# Check Docker is running
docker ps

# Check Docker resources
docker stats

# View full logs
docker-compose logs

# Stop and clean up
docker-compose down -v

# Try again
docker-compose up --build
```

### Backend can't reach database
```bash
# Check Neon is accessible
ping your-postgres-host.example.com

# Check backend logs
docker-compose logs backend

# Common causes:
# - Wrong credentials in .env
# - Neon firewall blocking IP
# - Network connectivity issue
```

### Redis connection fails
```bash
# Check Redis is running
docker-compose logs redis

# Test Redis connection (from inside backend container)
docker exec krikbuzz-backend redis-cli -h redis -p 6379 ping

# Should return: PONG
```

### Frontend can't connect to API
```bash
# Check CORS configuration
# Should allow: http://localhost:5173

# Test API directly
curl http://localhost:8080/api/health

# Check frontend logs
docker-compose logs frontend
```

---

## 📝 Configuration Files

### .env
```
Root directory - DO NOT commit to git
Contains all sensitive credentials
Used by docker-compose and Spring Boot
```

### docker-compose.yml
```
Orchestrates 3 services: redis, backend, frontend
Loads variables from .env
Maps ports and volumes
Defines health checks
```

### backend/Dockerfile
```
Multi-stage build
Downloads Maven dependencies
Builds JAR file
Runs Spring Boot on JRE
```

### frontend/Dockerfile
```
Builds React app with Vite
Serves with Nginx
Reverse proxies to backend
```

---

## ✅ Ready to Go!

Your environment is configured with:

✅ Neon PostgreSQL (production database)
✅ Redis (local caching & pub/sub)
✅ Gemini API (AI commentary)
✅ Groq API (AI fallback)
✅ JWT authentication
✅ All services configured

**Start the project:**
```bash
docker-compose up --build
```

**Then visit:**
```
http://localhost
```

**Login with:**
```
admin@krikbuzz.com / admin123
```

---

## 🎯 Next Steps

1. ✅ `.env` file created with your credentials
2. ✅ `docker-compose.yml` updated for Neon
3. 🚀 **Start services**: `docker-compose up --build`
4. 🌐 **Access frontend**: http://localhost
5. 🏏 **Watch demo match**: Auto-generated every 3 seconds
6. 🎮 **Login & enjoy**: Make predictions, chat, ask questions

---

**Happy streaming with KrikBuzz!** 🏏
