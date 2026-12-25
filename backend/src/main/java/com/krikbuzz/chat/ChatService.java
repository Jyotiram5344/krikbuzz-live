package com.krikbuzz.chat;

import com.krikbuzz.model.ChatMessage;
import com.krikbuzz.model.User;
import com.krikbuzz.repository.ChatMessageRepository;
import com.krikbuzz.repository.UserRepository;
import com.krikbuzz.ws.MatchWebSocketHandler;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ChatService {

    private static final int MAX_MESSAGE_LENGTH = 500;

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final RateLimitService rateLimitService;
    private final ModerationService moderationService;
    private final ObjectProvider<MatchWebSocketHandler> webSocketHandlerProvider;

    public ChatService(ChatMessageRepository chatMessageRepository,
                       UserRepository userRepository,
                       RateLimitService rateLimitService,
                       ModerationService moderationService,
                       ObjectProvider<MatchWebSocketHandler> webSocketHandlerProvider) {
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
        this.rateLimitService = rateLimitService;
        this.moderationService = moderationService;
        this.webSocketHandlerProvider = webSocketHandlerProvider;
    }

    public ChatMessage sendMessage(String matchId, UUID userId, String requestedUserName, String message) throws Exception {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message text is required");
        }
        String trimmed = message.trim();
        if (trimmed.length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException("Message cannot exceed " + MAX_MESSAGE_LENGTH + " characters");
        }

        // Rate limit check (5 messages / 10 seconds)
        if (!rateLimitService.isAllowed(userId)) {
            throw new TooManyRequestsException("Rate limit exceeded (max 5 messages per 10 seconds)");
        }

        // AI + keyword moderation check (returns HTTP 422 on violation)
        ModerationService.ModerationResult moderationResult = moderationService.moderate(trimmed);
        if (!moderationResult.isAllowed()) {
            throw new UnprocessableEntityException("Message blocked: " + moderationResult.getReason());
        }

        // Always trust authenticated DB user name when available
        String resolvedName = userRepository.findById(userId)
                .map(User::getName)
                .orElseGet(() -> (requestedUserName != null && !requestedUserName.isBlank())
                        ? requestedUserName.trim() : "Fan");

        ChatMessage chatMessage = new ChatMessage(matchId, userId, resolvedName, trimmed);
        ChatMessage saved = chatMessageRepository.save(chatMessage);

        // Broadcast to live WebSocket clients
        MatchWebSocketHandler handler = webSocketHandlerProvider.getIfAvailable();
        if (handler != null) {
            try {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "chat");
                payload.put("matchId", matchId);
                payload.put("data", saved);
                handler.broadcastMessage(matchId, payload);
            } catch (Exception e) {
                System.err.println("Chat WebSocket broadcast failed: " + e.getMessage());
            }
        }

        return saved;
    }

    public List<ChatMessage> getRecentMessages(String matchId) {
        return chatMessageRepository.findRecentMessages(matchId);
    }

    public static class TooManyRequestsException extends Exception {
        public TooManyRequestsException(String message) {
            super(message);
        }
    }

    public static class UnprocessableEntityException extends Exception {
        public UnprocessableEntityException(String message) {
            super(message);
        }
    }
}
