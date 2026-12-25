# Step-by-Step Backend Startup Guide

Follow these steps EXACTLY to avoid errors.

---

## 📋 Prerequisites Check

### Step 1: Verify Java 21
```bash
java --version
```

**Expected:**
```
openjdk version "21.0.x" 2024-XX-XX
OpenJDK Runtime Environment (build 21.0.x+YY-post-YY)
OpenJDK 64-Bit Server VM (build 21.0.x+YY-post-YY, mixed mode, sharing)
```

If NOT Java 21:
- Download: https://www.oracle.com/java/technologies/downloads/
- Install Java 21 JDK
- Restart terminal after installation

---

### Step 2: Verify Maven
```bash
mvn --version
```

**Expected:**
```
Apache Maven 3.9.x (...)
Maven home: C:\Program Files\Apache\apache-maven-3.9.x
```

If Maven not found:
- Download: https://maven.apache.org/download.cgi
- Extract to: `C:\Program Files\Apache\apache-maven-3.9.x`
- Add to PATH: `C:\Program Files\Apache\apache-maven-3.9.x\bin`
- Restart terminal

---

### Step 3: Verify .env File
```bash
dir c:\Users\jyoti\Desktop\krikbuzz-live\.env
```

**Expected:**
```
-a---- .env file exists
```

If NOT found:
```bash
copy c:\Users\jyoti\Desktop\krikbuzz-live\.env.example ^
     c:\Users\jyoti\Desktop\krikbuzz-live\.env
```

---

## 🏗️ Build Steps

### Step 4: Navigate to Backend
```bash
cd c:\Users\jyoti\Desktop\krikbuzz-live\backend
```

**Verify you see:**
- pom.xml
- Dockerfile
- src/ directory

### Step 5: Clean Previous Build
```bash
mvn clean
```

**Expected:**
```
[INFO] Deleting ...
[INFO] BUILD SUCCESS
```

### Step 6: Download Dependencies
```bash
mvn dependency:resolve
```

**Wait for completion** (may take 2-5 minutes first time)

**Expected:**
```
[INFO] BUILD SUCCESS
```

### Step 7: Compile Code
```bash
mvn clean compile
```

**Wait for completion** (may take 1-3 minutes)

**Expected:**
```
[INFO] BUILD SUCCESS
```

If you see errors here:
- Read the error message carefully
- Check `BACKEND_BUILD_FIXES.md` for the solution
- Apply the fix
- Run `mvn clean compile` again

### Step 8: Run Tests
```bash
mvn test
```

**Expected:**
```
[INFO] Tests run: 20, Failures: 0, Errors: 0
[INFO] BUILD SUCCESS
```

### Step 9: Full Build
```bash
mvn clean install
```

**Wait for completion** (may take 3-10 minutes)

**Expected:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: X.XXs
```

---

## ✅ Verify Build Success

### Step 10: Check JAR File
```bash
dir target\krikbuzz-backend-*.jar
```

**Expected:**
```
-a---- krikbuzz-backend-1.0.0.jar
```

If NOT found:
- Build failed
- Check error messages
- Refer to `BACKEND_BUILD_FIXES.md`

---

## 🚀 Run Application

### Step 11: Start Spring Boot
```bash
mvn spring-boot:run
```

**Wait for startup** (may take 20-30 seconds)

**Expected:**
```
Started KrikbuzzApplication in X seconds
Tomcat started on port(s): 8080
(Spring context initialized)
```

**Common startup messages:**
```
[INFO] Hibernate: create table if not exists users...
[INFO] Hibernate: create table if not exists matches...
[INFO] Hibernate: create table if not exists balls...
[INFO] Running Flyway migrations...
[INFO] Flyway: Successfully validated 1 migration (V1__init_schema)
[INFO] Flyway: Successfully applied 1 migration (V1__init_schema)
```

**Application is READY when you see:**
```
Started KrikbuzzApplication in X seconds
```

**DO NOT CLOSE THIS TERMINAL** - keep it running for the backend.

---

## 🧪 Test Application (New Terminal)

### Step 12: Open New Terminal

**Keep backend running in first terminal**
Open a NEW terminal window for testing.

### Step 13: Health Check
```bash
curl http://localhost:8080/api/health
```

**Expected:**
```
{"status":"ok"}
```

If NOT working:
- Verify backend terminal shows "Started..."
- Check for errors in backend terminal
- Restart backend

### Step 14: Check Logs
In the backend terminal, look for:

```
[INFO] Tomcat started on port(s): 8080
[INFO] Started KrikbuzzApplication in X seconds
```

If you see errors:
- Read the error message
- Refer to `BACKEND_BUILD_FIXES.md`
- Stop backend (Ctrl+C)
- Fix the issue
- Restart backend

---

## 🎯 Success Indicators

✅ You'll know it's working when:

1. **Backend terminal shows:**
```
Started KrikbuzzApplication in X seconds
```

2. **Health check returns:**
```
{"status":"ok"}
```

3. **Backend terminal has NO errors**

4. **You can see on port 8080:**
- API available at http://localhost:8080/api
- Health check at http://localhost:8080/api/health
- WebSocket at ws://localhost:8080/ws

---

## 📱 Frontend (Next Step)

Once backend is running successfully:

### Open New Terminal

```bash
cd c:\Users\jyoti\Desktop\krikbuzz-live\frontend

npm install
npm run dev
```

Then visit:
```
http://localhost:5173
```

---

## 🆘 Troubleshooting

### Backend won't start
1. Check Java: `java --version` (must be 21.x)
2. Check Maven: `mvn --version`
3. Check .env file exists
4. Check no other service on port 8080

### Build fails
1. Read the error message
2. Check `BACKEND_BUILD_FIXES.md`
3. Apply the fix
4. Rebuild with `mvn clean install`

### Application starts but health check fails
1. Wait 10 seconds
2. Check backend terminal for errors
3. Restart backend

### Port 8080 already in use
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace XXXX with PID)
taskkill /PID XXXX /F

# Then restart backend
mvn spring-boot:run
```

---

## 🎉 You're Done When...

✅ Backend terminal shows "Started KrikbuzzApplication"
✅ Health check returns {"status":"ok"}
✅ No errors in backend terminal
✅ Frontend loads at http://localhost:5173
✅ You can login with admin@krikbuzz.com / admin123

---

**Follow these steps exactly and your backend will run successfully!**
