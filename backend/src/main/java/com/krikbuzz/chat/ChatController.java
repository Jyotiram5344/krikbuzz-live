package com.krikbuzz.chat;

import com.krikbuzz.model.ChatMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/matches/{matchId}/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> sendMessage(
            @PathVariable String matchId,
            @RequestBody SendMessageRequest request) {
        try {
            // Get user ID from security context
            UUID userId = UUID.fromString((String) org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal());

            ChatMessage message = chatService.sendMessage(matchId, userId, request.getUserName(), request.getText());
            return ResponseEntity.status(HttpStatus.CREATED).body(message);

        } catch (ChatService.TooManyRequestsException e) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new ErrorResponse(e.getMessage()));

        } catch (ChatService.UnprocessableEntityException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(new ErrorResponse(e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<ChatMessage>> getMessages(@PathVariable String matchId) {
        List<ChatMessage> messages = chatService.getRecentMessages(matchId);
        return ResponseEntity.ok(messages);
    }

    public static class SendMessageRequest {
        private String userName;
        private String text;

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }
    }

    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
