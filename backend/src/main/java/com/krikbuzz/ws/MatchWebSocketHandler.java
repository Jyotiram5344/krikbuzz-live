
package com.krikbuzz.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.match.MatchService;
import com.krikbuzz.model.Ball;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class MatchWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(MatchWebSocketHandler.class);

    private final MatchService matchService;
    private final SessionRegistry sessionRegistry;
    private final ObjectProvider<RedisBallSubscriber> redisBallSubscriberProvider;
    private final ObjectMapper objectMapper;

    @Value("${app.redis.enabled:false}")
    private boolean redisEnabled;

    public MatchWebSocketHandler(
            MatchService matchService,
            SessionRegistry sessionRegistry,
            ObjectProvider<RedisBallSubscriber> redisBallSubscriberProvider,
            ObjectMapper objectMapper) {

        this.matchService = matchService;
        this.sessionRegistry = sessionRegistry;
        this.redisBallSubscriberProvider = redisBallSubscriberProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        try {
            String query = session.getUri() != null
                    ? session.getUri().getQuery()
                    : null;

            String matchId = extractQueryParam(query, "matchId");
            Integer since = extractIntQueryParam(query, "since", 0);

            if (matchId == null || matchId.isEmpty()) {
                session.close(
                        CloseStatus.BAD_DATA.withReason("Missing matchId")
                );
                return;
            }

            // Buffer live messages while replaying
            Queue<Ball> liveBuffer = new ConcurrentLinkedQueue<>();

            session.getAttributes().put("liveBuffer", liveBuffer);
            session.getAttributes().put("matchId", matchId);

            // Add session to pending registry
            sessionRegistry.addPendingSession(matchId, session);

            // Fetch missed balls from PostgreSQL
            List<Ball> missedBalls =
                    matchService.getBallsSince(matchId, since);

            // Send missed balls
            int lastSentSeq = since;

            for (Ball ball : missedBalls) {
                if (ball.getSeq() > lastSentSeq) {
                    sendBallMessage(session, ball);
                    lastSentSeq = ball.getSeq();
                }
            }

            // Drain buffered live balls
            Ball bufferedBall;

            while ((bufferedBall = liveBuffer.poll()) != null) {
                if (bufferedBall.getSeq() > lastSentSeq) {
                    sendBallMessage(session, bufferedBall);
                    lastSentSeq = bufferedBall.getSeq();
                }
            }

            // Store last sequence
            session.getAttributes().put("lastSeq", lastSentSeq);

            // Promote session to live
            sessionRegistry.removePendingSession(matchId, session);
            sessionRegistry.addLiveSession(matchId, session);

            // Subscribe to Redis when enabled (multi-instance mode); skip cleanly in single-instance mode
            if (redisEnabled) {
                try {
                    RedisBallSubscriber subscriber = redisBallSubscriberProvider.getIfAvailable();
                    if (subscriber != null) {
                        subscriber.subscribe(matchId);
                    }
                } catch (Exception redisEx) {
                    logger.warn("Redis subscription skipped for match {}: {}", matchId, redisEx.getMessage());
                }
            }

            logger.info(
                    "WebSocket connected for match: {}",
                    matchId
            );

        } catch (Exception e) {

            logger.error(
                    "Error establishing WebSocket connection",
                    e
            );

            if (session.isOpen()) {
                session.close(
                        CloseStatus.SERVER_ERROR.withReason(
                                "Internal server error"
                        )
                );
            }
        }
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message) throws Exception {

        // Server-to-client broadcasting
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus closeStatus) throws Exception {

        String matchId =
                (String) session.getAttributes().get("matchId");

        if (matchId != null) {

            sessionRegistry.removeLiveSession(matchId, session);
            sessionRegistry.removePendingSession(matchId, session);

            logger.info(
                    "WebSocket disconnected for match: {}",
                    matchId
            );
        }
    }

    @SuppressWarnings("unchecked")
    public void broadcastBall(String matchId, Ball ball)
            throws IOException {

        // Buffer live balls for any session currently replaying missed deliveries
        Set<WebSocketSession> pending = sessionRegistry.getPendingSessions(matchId);
        if (pending != null && !pending.isEmpty()) {
            for (WebSocketSession session : pending) {
                Object bufferObj = session.getAttributes().get("liveBuffer");
                if (bufferObj instanceof Queue<?>) {
                    ((Queue<Ball>) bufferObj).offer(ball);
                }
            }
        }

        Set<WebSocketSession> sessions =
                sessionRegistry.getLiveSessions(matchId);

        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        String ballJson = buildBallMessageJson(ball);
        TextMessage message = new TextMessage(ballJson);

        for (WebSocketSession session : sessions) {

            if (session.isOpen()) {

                try {
                    synchronized (session) {

                        Integer lastSeq = (Integer)
                                session.getAttributes()
                                        .getOrDefault("lastSeq", 0);

                        if (ball.getSeq() > lastSeq) {

                            session.sendMessage(message);

                            session.getAttributes().put(
                                    "lastSeq",
                                    ball.getSeq()
                            );
                        }
                    }

                } catch (IOException e) {

                    logger.error(
                            "Error sending ball to session",
                            e
                    );

                    sessionRegistry.removeLiveSession(
                            matchId,
                            session
                    );
                }
            }
        }
    }

    public void broadcastMessage(
            String matchId,
            Map<String, Object> message) throws IOException {

        Set<WebSocketSession> sessions =
                sessionRegistry.getLiveSessions(matchId);

        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        String messageJson =
                objectMapper.writeValueAsString(message);

        TextMessage wsMessage = new TextMessage(messageJson);

        for (WebSocketSession session : sessions) {

            if (session.isOpen()) {

                try {
                    synchronized (session) {
                        session.sendMessage(wsMessage);
                    }

                } catch (IOException e) {

                    logger.error(
                            "Error sending message to session",
                            e
                    );

                    sessionRegistry.removeLiveSession(
                            matchId,
                            session
                    );
                }
            }
        }
    }

    private String buildBallMessageJson(Ball ball) throws IOException {
        Map<String, Object> message = new HashMap<>();

        message.put("type", "ball");
        message.put("seq", ball.getSeq());
        message.put("matchId", ball.getMatchId());
        message.put("data", ball);

        return objectMapper.writeValueAsString(message);
    }

    private void sendBallMessage(
            WebSocketSession session,
            Ball ball) throws IOException {

        session.sendMessage(new TextMessage(buildBallMessageJson(ball)));
    }

    private String extractQueryParam(
            String query,
            String paramName) {

        if (query == null) {
            return null;
        }

        for (String param : query.split("&")) {

            String[] kv = param.split("=", 2);

            if (kv.length == 2 && kv[0].equals(paramName)) {
                return kv[1];
            }
        }

        return null;
    }

    private Integer extractIntQueryParam(
            String query,
            String paramName,
            Integer defaultValue) {

        String value = extractQueryParam(query, paramName);

        if (value != null && !value.isEmpty()) {

            try {
                return Integer.parseInt(value);

            } catch (NumberFormatException e) {

                logger.warn(
                        "Invalid integer query parameter: {}",
                        paramName
                );

                return defaultValue;
            }
        }

        return defaultValue;
    }
}
