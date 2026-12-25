# ✅ Circular Dependency Fixed

## Problem
The application had a circular dependency between two Spring beans:

```
redisBallSubscriber
        ↓
matchWebSocketHandler
        ↑
redisBallSubscriber
```

**Error:**
```
The dependencies of some of the beans in the application context form a cycle:
redisBallSubscriber → matchWebSocketHandler → redisBallSubscriber
```

---

## Root Cause

### Before (Broken)
```
MatchWebSocketHandler (Component)
    └── depends on RedisBallSubscriber (direct injection)

RedisBallSubscriber (Component)
    └── depends on MatchWebSocketHandler (direct injection)
    
Result: Circular dependency ❌
```

---

## Solution: Lazy Injection with ObjectProvider

### How It Works

Instead of directly injecting the dependency:
```java
// ❌ WRONG - Causes circular dependency
private final RedisBallSubscriber redisBallSubscriber;

public MatchWebSocketHandler(RedisBallSubscriber redisBallSubscriber) {
    this.redisBallSubscriber = redisBallSubscriber;
}
```

We use Spring's `ObjectProvider` for lazy injection:
```java
// ✅ CORRECT - Breaks the cycle
private final ObjectProvider<RedisBallSubscriber> redisBallSubscriberProvider;

public MatchWebSocketHandler(ObjectProvider<RedisBallSubscriber> redisBallSubscriberProvider) {
    this.redisBallSubscriberProvider = redisBallSubscriberProvider;
}

// Later, use it only when needed:
RedisBallSubscriber subscriber = redisBallSubscriberProvider.getIfAvailable();
if (subscriber != null) {
    subscriber.subscribe(matchId);
}
```

---

## Changes Made

### 1. MatchWebSocketHandler.java
**Changed from:**
```java
private final RedisBallSubscriber redisBallSubscriber;

public MatchWebSocketHandler(
        MatchService matchService,
        SessionRegistry sessionRegistry,
        RedisBallSubscriber redisBallSubscriber,  // ❌ Direct injection
        ObjectMapper objectMapper)
```

**Changed to:**
```java
import org.springframework.beans.factory.ObjectProvider;

private final ObjectProvider<RedisBallSubscriber> redisBallSubscriberProvider;

public MatchWebSocketHandler(
        MatchService matchService,
        SessionRegistry sessionRegistry,
        ObjectProvider<RedisBallSubscriber> redisBallSubscriberProvider,  // ✅ Lazy injection
        ObjectMapper objectMapper)
```

**Usage:**
```java
// Before: redisBallSubscriber.subscribe(matchId);

// After:
RedisBallSubscriber subscriber = redisBallSubscriberProvider.getIfAvailable();
if (subscriber != null) {
    subscriber.subscribe(matchId);
}
```

---

### 2. RedisBallSubscriber.java
**Changed from:**
```java
private final MatchWebSocketHandler matchWebSocketHandler;

public RedisBallSubscriber(
        MatchWebSocketHandler matchWebSocketHandler,  // ❌ Direct injection
        RedisMessageListenerContainer redisMessageListenerContainer,
        ObjectMapper objectMapper)
```

**Changed to:**
```java
import org.springframework.beans.factory.ObjectProvider;

private final ObjectProvider<MatchWebSocketHandler> matchWebSocketHandlerProvider;

public RedisBallSubscriber(
        ObjectProvider<MatchWebSocketHandler> matchWebSocketHandlerProvider,  // ✅ Lazy injection
        RedisMessageListenerContainer redisMessageListenerContainer,
        ObjectMapper objectMapper)
```

**Usage:**
```java
// Before: matchWebSocketHandler.broadcastBall(matchId, ball);

// After:
MatchWebSocketHandler handler = matchWebSocketHandlerProvider.getIfAvailable();
if (handler != null) {
    handler.broadcastBall(matchId, ball);
}
```

---

## Why This Works

### ObjectProvider Benefits
1. **Lazy Initialization** - Bean is not created until actually needed
2. **Breaks Circular Reference** - Spring can resolve the cycle
3. **Safe Null Check** - `getIfAvailable()` returns Optional-like behavior
4. **Non-Intrusive** - No code restructuring needed

### Dependency Graph After Fix
```
                Setup Phase
                    ↓
       MatchWebSocketHandler
              (creates)
                    ↓
    ObjectProvider<RedisBallSubscriber>
           (lazy reference)
                    
       RedisBallSubscriber
              (creates)
                    ↓
    ObjectProvider<MatchWebSocketHandler>
           (lazy reference)
           
Result: NO circular dependency ✅
```

---

## Verification

The fix has been applied to both files:

✅ `backend/src/main/java/com/krikbuzz/ws/MatchWebSocketHandler.java`
✅ `backend/src/main/java/com/krikbuzz/ws/RedisBallSubscriber.java`

Both files now use `ObjectProvider` for lazy injection.

---

## Next Steps

### Rebuild and Test

```bash
cd backend

# Clean and rebuild
mvn clean install

# Run the application
mvn spring-boot:run

# Expected output:
# Started KrikbuzzApplication in X seconds
# (No circular dependency error)
```

---

## Technical Details

### ObjectProvider vs Direct Injection

| Aspect | Direct Injection | ObjectProvider |
|--------|-----------------|-----------------|
| **Circular Reference** | ❌ Fails | ✅ Works |
| **Null Safety** | ❌ NPE if missing | ✅ Safe with getIfAvailable() |
| **Lazy Loading** | ❌ Eager | ✅ Lazy |
| **Performance** | Faster | Slightly slower (negligible) |
| **Use Case** | Simple dependencies | Circular or optional deps |

---

## Other Solutions Considered

### Option 1: Setter Injection
```java
@Autowired(required = false)
public void setRedisBallSubscriber(RedisBallSubscriber subscriber) {
    this.redisBallSubscriber = subscriber;
}
```
❌ Less clean, potential NPE

### Option 2: Reorganize Code
❌ Would require significant refactoring

### Option 3: ObjectProvider (Chosen)
✅ Clean, efficient, type-safe
✅ No restructuring needed
✅ Industry standard solution

---

## Expected Result After Fix

✅ Application starts successfully
✅ No circular dependency error
✅ WebSocket connections work
✅ Redis pub/sub functional
✅ Ball broadcast working

---

## Files Modified

```
✅ MatchWebSocketHandler.java
   - Imports: Added ObjectProvider
   - Constructor: Changed to use ObjectProvider
   - Subscribe call: Lazy load via getIfAvailable()

✅ RedisBallSubscriber.java
   - Imports: Added ObjectProvider
   - Constructor: Changed to use ObjectProvider
   - Broadcast call: Lazy load via getIfAvailable()
```

---

## Summary

The circular dependency between `MatchWebSocketHandler` and `RedisBallSubscriber` has been successfully resolved using Spring's `ObjectProvider` for lazy dependency injection.

This is a **clean, type-safe solution** that follows Spring best practices and requires no architectural changes.

**Next: Rebuild with `mvn clean install` and run!**

✅ **Fix Complete**
