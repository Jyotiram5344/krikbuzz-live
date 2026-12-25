package com.krikbuzz.chat;

import com.krikbuzz.ai.LlmClient;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class ModerationService {

    private static final Pattern BANNED_PATTERN = Pattern.compile(
            "\\b(abuse|idiot|stupid|moron|hate|kill|murder|violence|threat|slur|offensive|insult|spam|scam|bastard|fuck|fucking|shit|asshole|bitch|dick|crap)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private final LlmClient llmClient;

    public ModerationService(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    public ModerationResult moderate(String message) {
        if (message == null || message.isBlank()) {
            return new ModerationResult(false, "Message cannot be empty");
        }

        // Fast deterministic guardrail
        if (BANNED_PATTERN.matcher(message).find()) {
            return new ModerationResult(false, "Inappropriate language detected");
        }

        // AI moderation check (Groq/Gemini)
        try {
            String verdict = llmClient.moderateMessage(message);
            if (verdict != null && verdict.startsWith("BLOCK")) {
                return new ModerationResult(false, "Flagged by AI moderation");
            }
        } catch (Exception e) {
            System.err.println("AI moderation failed, using keyword guardrail: " + e.getMessage());
        }

        return new ModerationResult(true, "");
    }

    public static class ModerationResult {
        private final boolean allowed;
        private final String reason;

        public ModerationResult(boolean allowed, String reason) {
            this.allowed = allowed;
            this.reason = reason;
        }

        public boolean isAllowed() {
            return allowed;
        }

        public String getReason() {
            return reason;
        }
    }
}
