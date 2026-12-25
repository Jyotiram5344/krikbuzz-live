# Backend Build Fixes - Common Errors & Solutions

If you're seeing compilation errors, this document provides solutions for each one.

---

## 🔧 Common Backend Errors & Solutions

### Error 1: Import Errors - Missing ObjectMapper
**Error:**
```
error: cannot find symbol
symbol:   class ObjectMapper
location: class RedisBallSubscriber
```

**Solution:**
Ensure ObjectMapper is imported from Jackson. It should already be in the pom.xml, but verify the import in RedisBallSubscriber.java:

```java
import com.fasterxml.jackson.databind.ObjectMapper;
```

---

### Error 2: Circular Dependency Still Present
**Error:**
```
The dependencies of some of the beans in the application context form a cycle:
redisBallSubscriber → matchWebSocketHandler → redisBallSubscriber
```

**Solution:**
This should be fixed. If still happening, verify both files use `ObjectProvider`:

✅ Both files must have:
```java
import org.springframework.beans.factory.ObjectProvider;
```

✅ RedisBallSubscriber should have:
```java
private final ObjectProvider<MatchWebSocketHandler> matchWebSocketHandlerProvider;
```

✅ MatchWebSocketHandler should have:
```java
private final ObjectProvider<RedisBallSubscriber> redisBallSubscriberProvider;
```

---

### Error 3: Null Pointer on getIfAvailable()
**Error:**
```
NullPointerException: Cannot invoke method on null
```

**Solution:**
Always check if the provider returns null:

```java
// CORRECT
MatchWebSocketHandler handler = matchWebSocketHandlerProvider.getIfAvailable();
if (handler != null) {
    handler.broadcastBall(matchId, ball);
}

// WRONG
matchWebSocketHandlerProvider.getIfAvailable().broadcastBall(matchId, ball); // NPE!
```

---

### Error 4: Redis Connection Failed
**Error:**
```
Can't get a resource pool from the connection pool
Cannot get a connection
```

**Solution:**
Redis might not be running. This is NOT a compilation error, it's a runtime error.

For now, Redis is optional. The application will start without it.

---

### Error 5: PostgreSQL Connection Failed
**Error:**
```
ERROR: Could not get a connection
org.postgresql.util.PSQLException: Connection to localhost:5432 refused
```

**Solution:**
Check your `.env` file and database configuration in `application.yml`:

```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}
```

Your `.env` should have:
```
SPRING_DATASOURCE_URL=jdbc:postgresql://your-postgres-host.example.com:5432/neondb
SPRING_DATASOURCE_USERNAME=neondb_owner
SPRING_DATASOURCE_PASSWORD=your_db_password_here
```

---

### Error 6: JWT Secret Not Configured
**Error:**
```
No JWT secret found
Cannot create JWT
```

**Solution:**
Ensure `.env` has JWT_SECRET:

```
JWT_SECRET=krikbuzz_jwt_secret_2024_production_key_change_me_in_production
```

And it's in `application.yml`:
```yaml
app:
  jwt:
    secret: ${JWT_SECRET}
```

---

### Error 7: Missing Bean - ObjectMapper
**Error:**
```
No bean named 'objectMapper' found
```

**Solution:**
ObjectMapper should be auto-configured by Spring Boot. If missing, add to a configuration class:

Create file: `backend/src/main/java/com/krikbuzz/config/JacksonConfig.java`

```java
package com.krikbuzz.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {
    
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
```

---

### Error 8: Flyway Migration Error
**Error:**
```
ERROR: Flyway migration failed
ERROR: statement execution failure
ERROR: relation "users" already exists
```

**Solution:**
Database might have old schema. Two options:

**Option 1: Clean database (if safe)**
```bash
# In Neon console, delete all tables and restart
docker-compose down -v
docker-compose up --build
```

**Option 2: Skip migration**
Add to `application.yml`:
```yaml
spring:
  flyway:
    enabled: false
```

---

### Error 9: Entity Not Found
**Error:**
```
error: cannot find symbol: class User
error: cannot find symbol: class Match
```

**Solution:**
Ensure entity files exist in the right package:

✅ Required files:
- `backend/src/main/java/com/krikbuzz/model/User.java`
- `backend/src/main/java/com/krikbuzz/model/Match.java`
- `backend/src/main/java/com/krikbuzz/model/Ball.java`
- `backend/src/main/java/com/krikbuzz/model/Prediction.java`
- `backend/src/main/java/com/krikbuzz/model/ChatMessage.java`

---

### Error 10: Repository Not Found
**Error:**
```
error: cannot find symbol: interface UserRepository
```

**Solution:**
Ensure repository files exist:

✅ Required files:
- `backend/src/main/java/com/krikbuzz/repository/UserRepository.java`
- `backend/src/main/java/com/krikbuzz/repository/MatchRepository.java`
- `backend/src/main/java/com/krikbuzz/repository/BallRepository.java`
- `backend/src/main/java/com/krikbuzz/repository/PredictionRepository.java`
- `backend/src/main/java/com/krikbuzz/repository/ChatMessageRepository.java`

---

## 🚀 Clean Build Steps

If you're getting multiple errors, try this:

### Step 1: Full Clean
```bash
cd backend

# Delete Maven artifacts
rmdir /s /q target
rmdir /s /q .m2 (if exists)

# Delete local Maven cache
rmdir /s /q "%USERPROFILE%\.m2\repository\com\krikbuzz"
```

### Step 2: Verify Java
```bash
java --version
# Must show: openjdk version "21.x.x"
```

### Step 3: Verify Maven
```bash
mvn --version
# Must show: Apache Maven 3.9.x
```

### Step 4: Download Dependencies Only
```bash
mvn dependency:resolve
```

### Step 5: Compile Only
```bash
mvn clean compile
```

### Step 6: Full Build
```bash
mvn clean install
```

---

## 🔍 Debugging Build Issues

### See All Errors
```bash
mvn clean install 2>&1 | findstr /R "ERROR"
```

### Verbose Output
```bash
mvn clean install -X 2>&1 > build-debug.log
# Then check build-debug.log
```

### Skip Tests
```bash
mvn clean install -DskipTests
```

### Skip Code Generation
```bash
mvn clean install -Dmaven.javadoc.skip=true
```

---

## ✅ Successful Build Indicators

You'll see:
```
[INFO] BUILD SUCCESS
[INFO] Total time: X.XXs
[INFO] Finished at: 2024-XX-XX
```

And a JAR file will exist:
```
target/krikbuzz-backend-1.0.0.jar
```

---

## 📝 If Build Still Fails

1. **Copy the exact error message**
2. **Check the solution above**
3. **Apply the fix to the relevant file**
4. **Rebuild**

---

## 🎯 Next: Run the Application

Once build succeeds:

```bash
mvn spring-boot:run
```

You should see:
```
Started KrikbuzzApplication in X seconds
Tomcat started on port(s): 8080
```

Then test:
```bash
curl http://localhost:8080/api/health
# Should return: {"status":"ok"}
```

---

**All common backend build errors are covered here. If you encounter one, follow the solution!**
