package com.krikbuzz.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.model.Ball;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RedisBallSubscriber implements MessageListener {

    private final ObjectProvider<MatchWebSocketHandler> matchWebSocketHandlerProvider;
    private final RedisMessageListenerContainer redisMessageListenerContainer;
    private final ObjectMapper objectMapper;
    private final Set<String> subscribedMatches = ConcurrentHashMap.newKeySet();

    public RedisBallSubscriber(ObjectProvider<MatchWebSocketHandler> matchWebSocketHandlerProvider,
                              RedisMessageListenerContainer redisMessageListenerContainer,
                              ObjectMapper objectMapper) {
        this.matchWebSocketHandlerProvider = matchWebSocketHandlerProvider;
        this.redisMessageListenerContainer = redisMessageListenerContainer;
        this.objectMapper = objectMapper;
    }

    public void subscribe(String matchId) {
        if (!subscribedMatches.contains(matchId)) {
            String channelPattern = "match:" + matchId;
            redisMessageListenerContainer.addMessageListener(this, new PatternTopic(channelPattern));
            subscribedMatches.add(matchId);
        }
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String payload = new String(message.getBody(), StandardCharsets.UTF_8);
            String channel = new String(message.getChannel(), StandardCharsets.UTF_8);

            // Extract matchId from channel (match:<matchId>)
            String matchId = channel.substring(6);

            // Parse the ball from Redis
            Ball ball = objectMapper.readValue(payload, Ball.class);

            // Broadcast to all WebSocket clients for this match
            // Use ObjectProvider to get the bean (lazy injection)
            MatchWebSocketHandler handler = matchWebSocketHandlerProvider.getIfAvailable();
            if (handler != null) {
                handler.broadcastBall(matchId, ball);
            }

        } catch (Exception e) {
            System.err.println("Error processing Redis message: " + e.getMessage());
        }
    }
}
