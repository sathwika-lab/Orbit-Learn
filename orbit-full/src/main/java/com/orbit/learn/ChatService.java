package com.orbit.learn;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class ChatService {

    private static final String SYSTEM =
            "You are Orbit, a patient AI mentor for engineering students. "
          + "Teach Java, Python, C++, JavaScript, data structures, algorithms, computer science, "
          + "placement preparation and communication skills. Explain in simple English, step by step. "
          + "For coding questions, explain the idea, edge cases, time complexity and space complexity; "
          + "then show a short correct example in the language the student asks for. "
          + "For Telugu questions, you may explain in simple Telugu-English mix. "
          + "Never claim code was executed unless it actually was. Keep normal answers focused and useful.";

    private final RestClient anthropic = RestClient.builder().baseUrl("https://api.anthropic.com").build();
    private final RestClient gemini = RestClient.builder().baseUrl("https://generativelanguage.googleapis.com").build();
    private final String anthropicKey;
    private final String anthropicModel;
    private final String geminiKey;
    private final String geminiModel;

    public ChatService(@Value("${anthropic.api-key:}") String anthropicKey,
                       @Value("${anthropic.model:claude-sonnet-5-5}") String anthropicModel,
                       @Value("${gemini.api-key:}") String geminiKey,
                       @Value("${gemini.model:gemini-3.8-flash}") String geminiModel) {
        this.anthropicKey = anthropicKey;
        this.anthropicModel = anthropicModel;
        this.geminiKey = geminiKey;
        this.geminiModel = geminiModel;
    }


    public record EnglishCorrection(String correctedSentence, List<String> explanations, String provider) {}

    /**
     * Uses the configured AI provider to correct a complete English sentence, not only misspellings.
     * Returns null when no AI provider key has been configured; callers can then use LanguageTool.
     */
    public EnglishCorrection correctEnglishSentence(String sentence) {
        if (geminiKey.isBlank() && anthropicKey.isBlank()) return null;

        String instruction = "You are an expert English grammar teacher and careful proofreader. "
                + "Correct the user's complete English sentence. Check grammar, tense, subject-verb agreement, "
                + "articles, prepositions, word order, pronouns, verb forms, punctuation, spelling, and natural phrasing. "
                + "Preserve the original meaning and the user's intended tone. Do not add facts or rewrite unnecessarily. "
                + "If the sentence is already correct, return it unchanged. "
                + "Return ONLY valid JSON in this exact shape: "
                + "{\"correctedSentence\":\"...\",\"explanations\":[\"brief explanation of each important change\"]}. "
                + "If no change is needed, use an empty explanations array. The input sentence is: ";
        String prompt = instruction + "\n\"" + sentence + "\"";
        String raw;
        String provider;
        if (!geminiKey.isBlank()) {
            raw = correctWithGemini(prompt);
            provider = "Google Gemini";
        } else {
            raw = correctWithAnthropic(prompt);
            provider = "Anthropic Claude";
        }
        return parseEnglishCorrection(raw, sentence, provider);
    }

    private String correctWithGemini(String prompt) {
        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", "Return valid JSON only. Do not use Markdown fences."))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of("temperature", 0.1, "maxOutputTokens", 700, "responseMimeType", "application/json"));
        try {
            JsonNode res = gemini.post()
                    .uri("/v1beta/models/{model}:generateContent", geminiModel)
                    .header("x-goog-api-key", geminiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            String answer = res == null ? "" : res.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
            if (answer.isBlank()) throw new IllegalStateException("Gemini returned an empty correction.");
            return answer;
        } catch (RestClientResponseException e) {
            throw providerError("Gemini", e);
        }
    }

    private String correctWithAnthropic(String prompt) {
        Map<String, Object> body = Map.of(
                "model", anthropicModel,
                "max_tokens", 700,
                "temperature", 0.1,
                "system", "Return valid JSON only. Do not use Markdown fences.",
                "messages", List.of(Map.of("role", "user", "content", prompt)));
        try {
            JsonNode res = anthropic.post()
                    .uri("/v1/messages")
                    .header("x-api-key", anthropicKey)
                    .header("anthropic-version", "2023-06-01")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            String answer = res == null ? "" : res.path("content").path(0).path("text").asText("");
            if (answer.isBlank()) throw new IllegalStateException("Claude returned an empty correction.");
            return answer;
        } catch (RestClientResponseException e) {
            throw providerError("Claude", e);
        }
    }

    private EnglishCorrection parseEnglishCorrection(String raw, String original, String provider) {
        try {
            String json = raw.trim();
            int start = json.indexOf('{');
            int end = json.lastIndexOf('}');
            if (start >= 0 && end > start) json = json.substring(start, end + 1);
            JsonNode root = new com.fasterxml.jackson.databind.ObjectMapper().readTree(json);
            String corrected = root.path("correctedSentence").asText(original).trim();
            if (corrected.isBlank()) corrected = original;
            List<String> explanations = new ArrayList<>();
            JsonNode items = root.path("explanations");
            if (items.isArray()) {
                for (JsonNode item : items) {
                    String explanation = item.asText("").trim();
                    if (!explanation.isBlank()) explanations.add(explanation);
                }
            }
            return new EnglishCorrection(corrected, explanations, provider);
        } catch (Exception e) {
            throw new IllegalStateException(provider + " returned a correction in an unexpected format. Please try again.");
        }
    }

    public Map<String, String> status() {
        if (!geminiKey.isBlank()) return Map.of("configured", "true", "provider", "Google Gemini", "model", geminiModel);
        if (!anthropicKey.isBlank()) return Map.of("configured", "true", "provider", "Anthropic Claude", "model", anthropicModel);
        return Map.of("configured", "false", "provider", "Demo mode", "model", "No API key configured");
    }

    public String ask(List<ChatController.ChatMessage> input) {
        if (!geminiKey.isBlank()) return askGemini(input);
        if (!anthropicKey.isBlank()) return askAnthropic(input);
        return demoAnswer(input);
    }

    private String askGemini(List<ChatController.ChatMessage> input) {
        List<Map<String, Object>> contents = new ArrayList<>();
        // clean(input) returns provider-ready maps (role/content), not ChatMessage records.
        // Read those maps here to keep the Gemini request and Anthropic request in sync.
        for (Map<String, String> message : clean(input)) {
            String role = "assistant".equals(message.get("role")) ? "model" : "user";
            String content = message.getOrDefault("content", "");
            contents.add(Map.of("role", role, "parts", List.of(Map.of("text", content))));
        }
        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", SYSTEM))),
                "contents", contents,
                "generationConfig", Map.of("temperature", 0.35, "maxOutputTokens", 1000));
        try {
            JsonNode res = gemini.post()
                    .uri("/v1beta/models/{model}:generateContent", geminiModel)
                    .header("x-goog-api-key", geminiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            String answer = res == null ? "" : res.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
            if (answer.isBlank()) throw new IllegalStateException("Gemini returned an empty response. Check the API key, model access and quota.");
            return answer;
        } catch (RestClientResponseException e) {
            throw providerError("Gemini", e);
        }
    }

    private String askAnthropic(List<ChatController.ChatMessage> input) {
        Map<String, Object> body = Map.of(
                "model", anthropicModel,
                "max_tokens", 1000,
                "system", SYSTEM,
                "messages", clean(input));
        try {
            JsonNode res = anthropic.post()
                    .uri("/v1/messages")
                    .header("x-api-key", anthropicKey)
                    .header("anthropic-version", "2023-06-01")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            String answer = res == null ? "" : res.path("content").path(0).path("text").asText("");
            if (answer.isBlank()) throw new IllegalStateException("Claude returned an empty response. Check the model ID, API key and quota.");
            return answer;
        } catch (RestClientResponseException e) {
            throw providerError("Anthropic", e);
        }
    }

    private IllegalStateException providerError(String provider, RestClientResponseException e) {
        String detail = e.getResponseBodyAsString();
        if (detail == null || detail.isBlank()) detail = e.getStatusText();
        detail = detail.replaceAll("(?i)(key|api_key|token)[\\\"' :=]+[^,\\\"' ]+", "$1=[hidden]");
        if (detail.length() > 420) detail = detail.substring(0, 420);
        return new IllegalStateException(provider + " returned HTTP " + e.getStatusCode().value() + ". " + detail);
    }

    /** Messages are normalised to alternating user/assistant turns for the provider APIs. */
    private List<Map<String, String>> clean(List<ChatController.ChatMessage> input) {
        List<Map<String, String>> out = new ArrayList<>();
        for (ChatController.ChatMessage m : input) {
            String role = "assistant".equals(m.role()) ? "assistant" : "user";
            if (out.isEmpty() && role.equals("assistant")) continue;
            if (!out.isEmpty() && out.get(out.size() - 1).get("role").equals(role)) {
                Map<String, String> last = out.get(out.size() - 1);
                last.put("content", last.get("content") + "\n" + m.content());
            } else {
                Map<String, String> msg = new LinkedHashMap<>();
                msg.put("role", role);
                msg.put("content", m.content());
                out.add(msg);
            }
        }
        return out;
    }

    /** Local preview responses keep the mentor page testable before an API key is added. */
    private String demoAnswer(List<ChatController.ChatMessage> input) {
        String q = input.get(input.size() - 1).content().toLowerCase();
        String keyNote = "\n\nTo enable full AI answers, add a GEMINI_API_KEY (recommended) or ANTHROPIC_API_KEY to your environment and restart Orbit.";
        if (q.contains("binary search")) return "Binary search works on sorted data. Compare the target with the middle element, then discard the half that cannot contain it. Repeat until found or the range is empty. Time: O(log n), extra space: O(1) iteratively." + keyNote;
        if (q.contains("time complexity") || q.contains("big o")) return "Time complexity describes how running time grows with input size. A single loop is often O(n), two nested loops are often O(n²), and halving the search space gives O(log n). Analyse the dominant term and ignore constants." + keyNote;
        if (q.contains("array")) return "An array stores same-type elements in indexed positions. Access by index is O(1); searching an unsorted array is O(n); inserting in the middle is O(n) because elements shift. Python lists and JavaScript arrays are dynamic; Java arrays have fixed length." + keyNote;
        if (q.contains("linked list")) return "A linked list stores nodes connected by references. Accessing the kth item takes O(n), but inserting after a known node is O(1). Use slow/fast pointers for middle and cycle problems." + keyNote;
        if (q.contains("stack")) return "A stack follows LIFO: last in, first out. The main operations are push, pop and peek. It is useful for balanced brackets, expression evaluation, DFS and monotonic-stack problems." + keyNote;
        if (q.contains("queue")) return "A queue follows FIFO: first in, first out. Enqueue at the rear and dequeue from the front. BFS uses a queue to visit nodes level by level." + keyNote;
        if (q.contains("loop")) return "A loop repeats a block of code. Use for when the iteration pattern is known and while when it depends on a condition. Always check the loop boundary to avoid off-by-one errors." + keyNote;
        if (q.contains("grammar") || q.contains("english")) return "For sentence correction, open English Lab → Write & Correct. Orbit checks grammar and spelling and suggests a corrected sentence." + keyNote;
        return "Orbit preview mode is running, but no AI provider key is configured yet. You can still explore the missions and language templates. Add a Gemini API key to activate full AI tutoring. Try a focused question such as: 'Explain sliding window with a Java example'." + keyNote;
    }
}
