# Manual Setup Guide (Without Docker)

If Docker Desktop is not available or won't start, follow this manual setup guide.

---

## Prerequisites

### Backend
- **Java 21** (JDK, not JRE)
- **Maven 3.9+**
- **PostgreSQL client** (psql)

### Frontend
- **Node.js 18+** (with npm)

### Services
- **Neon PostgreSQL** (already configured)
- **Redis** (optional for local testing)

---

## ✅ Step 1: Verify Prerequisites

### Check Java
```bash
java --version

# Should show: openjdk version "21.x.x"
```

If not installed:
- Download from: https://www.oracle.com/java/technologies/downloads/
- Install Java 21 JDK

### Check Maven
```bash
mvn --version

# Should show: Apache Maven 3.9.x
```

If not installed:
- Download from: https://maven.apache.org/download.cgi
- Extract and add to PATH

### Check Node.js
```bash
node --version
npm --version

# Should show: v18.x.x and 9.x.x+
```

If not installed:
- Download from: https://nodejs.org/
- Install Node.js 18 LTS

### Check PostgreSQL Client
```bash
psql --version

# Should show: psql (PostgreSQL) 14+
```

If not installed:
- Download from: https://www.postgresql.org/download/windows/

---

## 📝 Step 2: Configure Backend

### Navigate to Backend
```bash
cd backend
```

### Edit application.yml

Open `src/main/resources/application.yml` and verify database connection:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://your-postgres-host.example.com:5432/neondb
    username: neondb_owner
    password: your_db_password_here
```

This should already be configured from `.env`.

### Test Database Connection

```bash
# Test Neon connection
psql -h your-postgres-host.example.com \
     -U neondb_owner \
     -d neondb \
     -c "SELECT 1;"

# Should return:
# ?column?
# ----------
#        1
# (1 row)
```

If connection fails:
- Check your credentials in `.env`
- Check internet connectivity
- Check Neon firewall settings

---

## 🚀 Step 3: Start Backend

### Build Backend
```bash
# From backend/ directory
mvn clean install

# This may take 2-5 minutes on first run
# It downloads all dependencies and compiles
```

### Run Backend
```bash
mvn spring-boot:run

# Expected output:
# Started KrikbuzzApplication in X seconds
# Tomcat started on port(s): 8080
```

**Backend is now running at:** http://localhost:8080

---

## 🎨 Step 4: Start Frontend

### Open New Terminal (Don't close backend terminal)

```bash
# Navigate to frontend
cd c:\Users\jyoti\Desktop\krikbuzz-live\frontend

# Install dependencies
npm install

# This downloads all React packages (may take 1-2 minutes)
```

### Run Frontend Dev Server
```bash
npm run dev

# Expected output:
# VITE v5.x.x ready in XXX ms
# ➜  Local:   http://localhost:5173/
```

**Frontend is now running at:** http://localhost:5173

---

## ✅ Step 5: Verify Everything Works

### Test Backend Health
```bash
curl http://localhost:8080/api/health

# Should return: {"status":"ok"}
```

### Test Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@krikbuzz.com",
    "password": "admin123"
  }'

# Should return JWT token
```

### Open Frontend
Open browser:
```
http://localhost:5173
```

You should see the login page.

---

## 🎮 Step 6: Login and Test

### Login
```
Email: admin@krikbuzz.com
Password: admin123
```

### Test Features

1. **Watch Match** - Demo match auto-starts
2. **Make Prediction** - Try predicting next over
3. **Chat** - Send a message
4. **Ask Question** - Ask about match stats
5. **Check Leaderboard** - See your score

---

## 🔄 Troubleshooting Manual Setup

### Backend won't start

**Error: "Failed to connect to database"**
```bash
# Check database connection
psql -h your-postgres-host.example.com \
     -U neondb_owner \
     -d neondb \
     -c "SELECT 1;"

# If fails, check:
# 1. Credentials in .env
# 2. Internet connectivity
# 3. Neon firewall (may need to whitelist your IP)
```

**Error: "Port 8080 already in use"**
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process
taskkill /PID <PID> /F

# Or use different port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

**Error: "Maven not found"**
```bash
# Add Maven to PATH
# 1. Find Maven installation
# 2. Add C:\path\to\maven\bin to Windows PATH
# 3. Restart terminal and try again
```

### Frontend won't start

**Error: "Port 5173 already in use"**
```bash
# Find and kill process
netstat -ano | findstr :5173
taskkill /PID <PID> /F

# Or use different port
npm run dev -- --port 3000
```

**Error: "npm not found"**
```bash
# Restart terminal after installing Node.js
# Or reinstall Node.js
```

**Error: "Module not found"**
```bash
# Delete node_modules and reinstall
rmdir node_modules -Force -Recurse
npm install
```

### Both running but can't login

**Error: "API not responding"**
```bash
# Check backend is running
curl http://localhost:8080/api/health

# If not running, restart it
# If running, check frontend is pointing to correct URL
# Should be: http://localhost:8080
```

---

## 📊 Expected URLs

| Service | URL |
|---------|-----|
| Backend API | http://localhost:8080/api |
| Frontend | http://localhost:5173 |
| Health Check | http://localhost:8080/api/health |

---

## 🎯 Commands Reference

### Backend (Terminal 1)
```bash
# Navigate
cd backend

# Build
mvn clean install

# Run
mvn spring-boot:run

# Stop: Press Ctrl+C
```

### Frontend (Terminal 2)
```bash
# Navigate
cd frontend

# Install
npm install

# Run
npm run dev

# Stop: Press Ctrl+C
```

---

## 🔄 Stopping Services

### Stop Backend
```bash
# In backend terminal, press Ctrl+C
^C
```

### Stop Frontend
```bash
# In frontend terminal, press Ctrl+C
^C
```

---

## 🚀 To Restart

### Just restart the terminals:

```bash
# Terminal 1: Backend
cd c:\Users\jyoti\Desktop\krikbuzz-live\backend
mvn spring-boot:run

# Terminal 2: Frontend
cd c:\Users\jyoti\Desktop\krikbuzz-live\frontend
npm run dev
```

---

## 📈 Performance Notes

- **First build may take 5-10 minutes** (Maven downloads dependencies)
- **First npm install may take 2-3 minutes** (Node downloads packages)
- **Subsequent runs will be faster** (cached dependencies)

---

## ✅ Manual Setup Complete!

You should now have:

✅ Backend running on :8080
✅ Frontend running on :5173
✅ Database connected to Neon
✅ Ready to login and use

---

## 🎉 Next Steps

1. Open http://localhost:5173
2. Login with admin@krikbuzz.com / admin123
3. Watch demo match
4. Make predictions
5. Chat with fans
6. Enjoy! 🏏

---

## 💡 Tip

Keep both terminals open and visible so you can see logs from both backend and frontend.

If you see errors, check the logs in the respective terminals and refer to the troubleshooting section above.

---

**Manual setup complete! Enjoy KrikBuzz!** 🏏
