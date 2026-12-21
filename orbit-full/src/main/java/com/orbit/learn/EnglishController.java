package com.orbit.learn;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class EnglishController {

    public record CheckIn(@NotBlank @Size(max = 1000) String sentence) {}
    public record Correction(String original, String suggestion, String explanation, List<String> alternatives) {}
    public record CheckOut(boolean correct, String correctedSentence, String message,
                           List<Correction> corrections, String service) {}

    private final RestClient languageTool = RestClient.builder().baseUrl("https://api.languagetool.org").build();
    private final RateLimiter limiter;
    private final ChatService chatService;

    public EnglishController(RateLimiter limiter, ChatService chatService) {
        this.limiter = limiter;
        this.chatService = chatService;
    }

    @PostMapping("/api/english/check")
    public CheckOut check(@Valid @RequestBody CheckIn in, HttpServletRequest request) {
        long uid = AuthInterceptor.uid(request);
        if (!limiter.allow("english:u" + uid)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.TOO_MANY_REQUESTS,
                    "Please wait a minute before checking another sentence.");
        }
        String sentence = in.sentence().trim();
        if (sentence.isBlank()) {
            return new CheckOut(false, sentence, "Enter a sentence to check.", List.of(), "LanguageTool");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("text", sentence);
        form.add("language", "en-US");
        // Picky mode enables additional grammar and style rules, not just spelling rules.
        form.add("level", "picky");
        com.fasterxml.jackson.databind.JsonNode response = null;
        boolean languageToolAvailable = true;
        try {
            response = languageTool.post()
                    .uri("/v2/check")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(com.fasterxml.jackson.databind.JsonNode.class);
        } catch (org.springframework.web.client.RestClientException ex) {
            // AI correction can still work if the public LanguageTool service is temporarily unavailable.
            languageToolAvailable = false;
        }

        List<Correction> corrections = new ArrayList<>();
        StringBuilder corrected = new StringBuilder(sentence);
        List<com.fasterxml.jackson.databind.JsonNode> replacements = new ArrayList<>();
        var matches = response == null ? com.fasterxml.jackson.databind.node.JsonNodeFactory.instance.arrayNode()
                : response.path("matches");
        for (var match : matches) {
            var opts = match.path("replacements");
            List<String> alternatives = new ArrayList<>();
            for (int i = 0; i < Math.min(3, opts.size()); i++) {
                String value = opts.path(i).path("value").asText("");
                if (!value.isBlank()) alternatives.add(value);
            }
            int offset = match.path("offset").asInt(-1);
            int length = match.path("length").asInt(0);
            if (offset >= 0 && length >= 0 && offset + length <= sentence.length()) {
                String original = sentence.substring(offset, offset + length);
                String suggestion = alternatives.isEmpty() ? "" : alternatives.get(0);
                corrections.add(new Correction(original, suggestion,
                        match.path("message").asText("Review this phrase."), alternatives));
                if (!suggestion.isBlank()) replacements.add(match);
            }
        }
        replacements.sort(Comparator.comparingInt((com.fasterxml.jackson.databind.JsonNode n) -> n.path("offset").asInt()).reversed());
        for (var match : replacements) {
            int offset = match.path("offset").asInt();
            int length = match.path("length").asInt();
            String suggestion = match.path("replacements").path(0).path("value").asText("");
            if (offset >= 0 && offset + length <= corrected.length()) {
                corrected.replace(offset, offset + length, suggestion);
            }
        }
        String languageToolSentence = corrected.toString();
        ChatService.EnglishCorrection aiCorrection = null;
        boolean aiConfigured = "true".equals(chatService.status().get("configured"));
        try {
            aiCorrection = chatService.correctEnglishSentence(sentence);
        } catch (RuntimeException ex) {
            // Keep the writing checker usable even when an external AI provider is down or its
            // key/quota is invalid. LanguageTool's grammar and spelling checks remain available.
        }

        String finalSentence = languageToolSentence;
        String service = languageToolAvailable
                ? "LanguageTool (grammar, spelling and advanced style rules)"
                : "LanguageTool temporarily unavailable";
        if (aiCorrection != null) {
            // Prefer a contextual AI rewrite when it actually changes the sentence. If AI says
            // no changes are needed, retain LanguageTool's suggested corrections.
            String aiSentence = aiCorrection.correctedSentence();
            if (!aiSentence.isBlank() && (!aiSentence.equals(sentence) || languageToolSentence.equals(sentence))) {
                finalSentence = aiSentence;
            }
            service = aiCorrection.provider() + (languageToolAvailable ? " + LanguageTool" : " (LanguageTool unavailable)");
            if (!aiCorrection.explanations().isEmpty()) {
                String explanation = String.join(" ", aiCorrection.explanations());
                corrections.add(0, new Correction("Full sentence", finalSentence, explanation, List.of(finalSentence)));
            }
        } else if (aiConfigured && languageToolAvailable) {
            service = "LanguageTool fallback (AI correction unavailable)";
        } else if (aiConfigured) {
            service = "AI and LanguageTool unavailable";
        }
        boolean checkerAvailable = aiCorrection != null || languageToolAvailable;
        boolean correct = checkerAvailable && sentence.equals(finalSentence) && corrections.isEmpty();
        String message;
        if (!checkerAvailable) {
            message = "I couldn't reach the grammar services. Check your internet connection and AI API settings, then try again.";
        } else if (correct) {
            message = "Great! Your sentence looks correct. I checked grammar, tense, sentence structure, punctuation and spelling.";
        } else {
            message = "I checked the complete sentence for grammar, tense, sentence structure, word choice, punctuation and spelling. Review the corrected version below.";
        }
        return new CheckOut(correct, finalSentence, message, corrections, service);
    }
}
