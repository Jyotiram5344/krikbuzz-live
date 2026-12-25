# ⚠️ Docker Daemon Not Running

## Issue
Docker daemon is not running on your system. 

**Error:**
```
failed to connect to the docker API at npipe:////./pipe/dockerDesktopLinuxEngine
```

---

## ✅ Solution: Start Docker Desktop

### Step 1: Open Docker Desktop

**Method 1: Using Start Menu**
1. Click Windows Start button
2. Search for "Docker Desktop"
3. Click to launch Docker Desktop
4. Wait for Docker icon to appear in system tray (may take 1-2 minutes)

**Method 2: Using Command Line**
```bash
# Start Docker Desktop
"C:\Program Files\Docker\Docker\Docker Desktop.exe"

# Or if installed elsewhere, adjust path accordingly
```

### Step 2: Verify Docker is Running
```bash
docker ps

# Should show:
# CONTAINER ID   IMAGE     COMMAND   CREATED   STATUS    PORTS     NAMES
# (empty list is fine)
```

### Step 3: Wait for Docker to Be Ready

After starting Docker Desktop, **wait 1-2 minutes** for it to fully initialize.

You should see:
- Docker icon in system tray ✅
- System tray icon shows "Docker Desktop is running"

---

## 🚀 Once Docker is Running

### Step 1: Navigate to Project
```bash
cd c:\Users\jyoti\Desktop\krikbuzz-live
```

### Step 2: Verify .env File
```bash
dir .env

# Should show: .env file exists
```

### Step 3: Start KrikBuzz
```bash
docker-compose up --build
```

**Expected Output:**
```
Creating network "krikbuzz-network" with driver "bridge"
Pulling redis (redis:7-alpine)...
Building backend...
Building frontend...
Starting krikbuzz-redis...
Starting krikbuzz-backend...
Starting krikbuzz-frontend...
```

### Step 4: Wait for Services to Start

Watch for these messages:
```
✅ krikbuzz-redis is healthy
✅ krikbuzz-backend: Started KrikbuzzApplication in X seconds
✅ krikbuzz-frontend: Nginx running
```

This may take 2-5 minutes on first run.

### Step 5: Access Application
Open browser:
```
http://localhost
```

### Step 6: Login
```
Email: admin@krikbuzz.com
Password: admin123
```

---

## 🛠 Troubleshooting Docker Startup

### Docker Desktop won't start?

**Try:**
1. Restart your computer
2. Uninstall and reinstall Docker Desktop
3. Download from: https://www.docker.com/products/docker-desktop

### Still having issues?

Check if Hyper-V is enabled:
```bash
# Check Hyper-V status
Get-WindowsOptionalFeature -Online -FeatureName Microsoft-Hyper-V
```

Should show:
```
State : Enabled
```

If not enabled, enable it:
```bash
# Run as Administrator
Enable-WindowsOptionalFeature -Online -FeatureName Microsoft-Hyper-V
```

Then restart your computer.

---

## 📋 Docker Desktop Installation Check

To confirm Docker Desktop is properly installed:

```bash
# Check Docker version
docker --version

# Check Docker Compose version
docker-compose --version

# Check if daemon can be reached
docker info

# Should show:
# Client: Docker Engine - Community
# Server: Docker Engine - Community
# ...
```

---

## 🎯 Next Steps

1. ✅ Start Docker Desktop
2. ✅ Wait 1-2 minutes for it to initialize
3. ✅ Run `docker-compose up --build`
4. ✅ Open http://localhost
5. ✅ Login with admin@krikbuzz.com / admin123

---

## 📞 Still Stuck?

### Option 1: Run Backend Locally (Without Docker)

**Prerequisites:**
- Java 21 (JDK)
- Maven 3.9+
- PostgreSQL client
- Neon database access

**Steps:**
```bash
# Terminal 1: Backend
cd backend
mvn clean install
mvn spring-boot:run

# Terminal 2: Frontend
cd frontend
npm install
npm run dev
```

### Option 2: Use Alternative Deployment

If Docker won't work, we can:
1. Deploy backend to Java hosting
2. Deploy frontend to Vercel/Netlify
3. Keep database on Neon

Would you like help with this?

---

## ✅ Docker Desktop Status

**To check if Docker Desktop is running:**

```bash
# Check if Docker daemon is accessible
docker ps

# If you see this error:
# "failed to connect to the docker API"
# Docker daemon is NOT running

# If you see this:
# "CONTAINER ID   IMAGE   COMMAND   CREATED   STATUS   PORTS   NAMES"
# Docker daemon IS running ✅
```

---

## 🎉 Once Docker Starts

Your KrikBuzz project will immediately:

1. Pull required images (Redis, build tools)
2. Build backend JAR
3. Build frontend bundle
4. Start all 3 services
5. Run database migrations
6. Create demo match
7. Be accessible at http://localhost

**No additional setup needed!**

---

**Start Docker Desktop now → Then run project → Enjoy!** 🏏
