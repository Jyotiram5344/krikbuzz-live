package com.krikbuzz.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class LlmClient {

    public static final String REFUSAL_MESSAGE = "I don't have that information in the match data.";

    private static final long RATE_LIMIT_COOLDOWN_MS = 15 * 60 * 1000L; // 15 min on 429
    private static final long AUTH_ERROR_COOLDOWN_MS = 60 * 60 * 1000L; // 60 min on 401/403
    private static final long COMMENTARY_MIN_INTERVAL_MS = 3 * 60 * 1000L; // preserve free-tier quota

    @Value("${app.llm.gemini-api-key:}")
    private String geminiApiKey;

    @Value("${app.llm.groq-api-key:}")
    private String groqApiKey;

    @Value("${app.llm.gemini-model:gemini-2.0-flash}")
    private String geminiModel;

    @Value("${app.llm.groq-model:openai/gpt-oss-20b}")
    private String groqModel;

    @Value("${app.llm.commentary-enabled:false}")
    private boolean llmCommentaryEnabled;

    @Value("${app.llm.temperature:0.0}")
    private double temperature;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private final AtomicLong groqCooldownUntil = new AtomicLong(0);
    private final AtomicLong geminiCooldownUntil = new AtomicLong(0);
    private final AtomicLong lastCommentaryCallAt = new AtomicLong(0);

    public LlmClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public String generateCommentary(String ballDescription, String scoreContext) {
        // Reserve free-tier LLM quota for Ask the Match & AI Moderation unless explicitly enabled
        long now = System.currentTimeMillis();
        if (llmCommentaryEnabled && now - lastCommentaryCallAt.get() >= COMMENTARY_MIN_INTERVAL_MS) {
            if (lastCommentaryCallAt.compareAndSet(lastCommentaryCallAt.get(), now)) {
                String systemPrompt = "You are a crisp cricket commentator. Write exactly ONE vivid sentence of commentary " +
                        "using ONLY the delivery facts provided. Do not invent player stats, records, or scores not given.";
                String userPrompt = "Ball: " + ballDescription +
                        (scoreContext != null && !scoreContext.isBlank() ? "\nScore context: " + scoreContext : "");

                String result = callAvailableProvider(systemPrompt, userPrompt, 0.2, 80);
                if (result != null && !result.isBlank()) {
                    return cleanSingleLine(result);
                }
            }
        }
        return generateDefaultCommentary(ballDescription);
    }

    public String answerQuestion(String question, String matchStatsJson) {
        String systemPrompt = "You are a strict, fact-grounded cricket stats assistant. " +
                "Answer the user's question ONLY using the numbers and names present in MATCH_FACTS JSON. " +
                "Never invent, guess, extrapolate, or use outside knowledge. " +
                "If the answer cannot be determined strictly from MATCH_FACTS, reply EXACTLY: " +
                REFUSAL_MESSAGE +
                "\n\nMATCH_FACTS:\n" + matchStatsJson;

        String result = callAvailableProvider(systemPrompt, question, temperature, 180);
        if (result != null && !result.isBlank()) {
            return result.trim();
        }
        return null;
    }

    public String moderateMessage(String message) {
        String systemPrompt = "You are a chat safety moderator for a live cricket app. " +
                "Reply with ONLY one word: ALLOW or BLOCK. " +
                "Reply BLOCK if the message contains hate speech, slurs, harassment, threats, violence, sexual abuse, " +
                "severe profanity, or spam/scams. Friendly cricket banter and cheering should be ALLOW.";
        String result = callAvailableProvider(systemPrompt, "Message: " + message, 0.0, 10);
        return result != null ? result.trim().toUpperCase() : null;
    }

    public String generateInningsSummary(String matchStatsJson) {
        String systemPrompt = "You are a cricket analyst. Write a short innings summary with EXACTLY 3 concise highlights " +
                "using ONLY the facts in MATCH_FACTS JSON. Do not invent numbers.";
        String result = callAvailableProvider(systemPrompt, "MATCH_FACTS:\n" + matchStatsJson, 0.0, 220);
        return result != null && !result.isBlank() ? result.trim() : null;
    }

    private String callAvailableProvider(String systemPrompt, String userPrompt, double temp, int maxTokens) {
        long now = System.currentTimeMillis();
        boolean groqReady = isNotBlank(groqApiKey) && now >= groqCooldownUntil.get();
        boolean geminiReady = isNotBlank(geminiApiKey) && now >= geminiCooldownUntil.get();

        if (!groqReady && !geminiReady) {
            return null;
        }

        // Prefer Groq when key is a standard gsk_ key (or Gemini is not AIza-prefixed)
        boolean groqFirst = groqReady && (groqApiKey.startsWith("gsk_") || !geminiReady || !geminiApiKey.startsWith("AIza"));

        if (groqFirst) {
            String res = callGroq(systemPrompt, userPrompt, temp, maxTokens);
            if (res != null) return res;
            if (geminiReady) return callGemini(systemPrompt, userPrompt, temp, maxTokens);
        } else {
            if (geminiReady) {
                String res = callGemini(systemPrompt, userPrompt, temp, maxTokens);
                if (res != null) return res;
            }
            if (groqReady) return callGroq(systemPrompt, userPrompt, temp, maxTokens);
        }
        return null;
    }

    private String callGroq(String systemPrompt, String userPrompt, double temp, int maxTokens) {
        try {
            String url = "https://api.groq.com/openai/v1/chat/completions";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey.trim());

            Map<String, Object> body = new HashMap<>();
            body.put("model", groqModel);
            body.put("temperature", temp);
            body.put("max_tokens", maxTokens);
            body.put("messages", List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", userPrompt)
            ));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode content = root.path("choices").path(0).path("message").path("content");
                if (content.isTextual()) {
                    return content.asText();
                }
            }
        } catch (HttpClientErrorException e) {
            handleCooldown("Groq", e.getStatusCode().value(), groqCooldownUntil, e.getMessage());
        } catch (Exception e) {
            System.err.println("Groq API call failed: " + e.getMessage());
        }
        return null;
    }

    private String callGemini(String systemPrompt, String userPrompt, double temp, int maxTokens) {
        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" +
                    geminiModel + ":generateContent?key=" + geminiApiKey.trim();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();
            body.put("system_instruction", Map.of("parts", List.of(Map.of("text", systemPrompt))));
            body.put("contents", List.of(Map.of("parts", List.of(Map.of("text", userPrompt)))));
            body.put("generationConfig", Map.of(
                    "temperature", temp,
                    "maxOutputTokens", maxTokens
            ));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
                if (text.isTextual()) {
                    return text.asText();
                }
            }
        } catch (HttpClientErrorException e) {
            handleCooldown("Gemini", e.getStatusCode().value(), geminiCooldownUntil, e.getMessage());
        } catch (Exception e) {
            System.err.println("Gemini API call failed: " + e.getMessage());
        }
        return null;
    }

    private void handleCooldown(String provider, int statusCode, AtomicLong cooldownUntil, String message) {
        long now = System.currentTimeMillis();
        if (statusCode == 429) {
            cooldownUntil.set(now + RATE_LIMIT_COOLDOWN_MS);
            System.err.println(provider + " rate limited (429); pausing calls for 15 minutes.");
        } else if (statusCode == 401 || statusCode == 403) {
            cooldownUntil.set(now + AUTH_ERROR_COOLDOWN_MS);
            System.err.println(provider + " access denied (" + statusCode + "); pausing calls for 60 minutes.");
        } else {
            System.err.println(provider + " API call failed (" + statusCode + "): " + message);
        }
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    private String cleanSingleLine(String text) {
        return text.replaceAll("\\s+", " ").trim();
    }

    private String generateDefaultCommentary(String ballDescription) {
        return ballDescription;
    }
}
