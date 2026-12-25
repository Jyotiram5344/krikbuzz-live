package com.krikbuzz.ws;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionRegistry {

    // matchId -> Set<WebSocketSession> (live sessions)
    private final ConcurrentHashMap<String, Set<WebSocketSession>> liveSessions = new ConcurrentHashMap<>();

    // matchId -> Set<WebSocketSession> (pending sessions during replay)
    private final ConcurrentHashMap<String, Set<WebSocketSession>> pendingSessions = new ConcurrentHashMap<>();

    public void addLiveSession(String matchId, WebSocketSession session) {
        liveSessions.computeIfAbsent(matchId, k -> Collections.newSetFromMap(new ConcurrentHashMap<>()))
                .add(session);
    }

    public void removeLiveSession(String matchId, WebSocketSession session) {
        Set<WebSocketSession> sessions = liveSessions.get(matchId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                liveSessions.remove(matchId);
            }
        }
    }

    public Set<WebSocketSession> getLiveSessions(String matchId) {
        return liveSessions.get(matchId);
    }

    public void addPendingSession(String matchId, WebSocketSession session) {
        pendingSessions.computeIfAbsent(matchId, k -> Collections.newSetFromMap(new ConcurrentHashMap<>()))
                .add(session);
    }

    public void removePendingSession(String matchId, WebSocketSession session) {
        Set<WebSocketSession> sessions = pendingSessions.get(matchId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                pendingSessions.remove(matchId);
            }
        }
    }

    public Set<WebSocketSession> getPendingSessions(String matchId) {
        return pendingSessions.get(matchId);
    }

    public int getLiveSessionCount(String matchId) {
        Set<WebSocketSession> sessions = liveSessions.get(matchId);
        return sessions != null ? sessions.size() : 0;
    }
}
