package com.orbit.learn;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    public record ChatMessage(@NotBlank String role, @NotBlank @Size(max = 3000) String content) {}
    public record ChatRequest(@NotEmpty @Size(max = 12) List<@Valid ChatMessage> messages) {}
    public record ChatResponse(String answer) {}

    private final ChatService service;
    private final RateLimiter limiter;

    public ChatController(ChatService service, RateLimiter limiter) {
        this.service = service;
        this.limiter = limiter;
    }

    @GetMapping("/api/ai/status")
    public Map<String, String> status() {
        return service.status();
    }

    @PostMapping("/api/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest req, HttpServletRequest http) {
        if (!limiter.allow("ai:u" + http.getAttribute("userId"))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new ChatResponse("Too many questions. Please wait a minute and try again."));
        }
        try {
            return ResponseEntity.ok(new ChatResponse(service.ask(req.messages())));
        } catch (Exception e) {
            String message = e.getMessage() == null ? "Unknown AI provider error." : e.getMessage();
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(new ChatResponse("AI request failed: " + message));
        }
    }
}
