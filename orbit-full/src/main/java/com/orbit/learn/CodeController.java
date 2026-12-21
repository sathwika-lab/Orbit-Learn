package com.orbit.learn;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Runs learner code on Judge0's isolated execution service. Code is never run
 * as a local process on the machine hosting Orbit.
 */
@RestController
@RequestMapping("/api/code")
public class CodeController {
    private static final String JUDGE0 = "https://ce.judge0.com";
    // Active language IDs listed by the public Judge0 CE language catalogue.
    private static final Map<String, Integer> LANGUAGE_IDS = Map.of(
            "Java", 62,          // Java OpenJDK 13.0.1
            "Python 3", 71,     // Python 3.8.1
            "C++17", 54,        // C++ GCC 9.2.0; compile option below selects C++17
            "JavaScript", 63    // Node.js 12.14.0
    );

    private final ObjectMapper mapper;
    private final HttpClient client;
    private final RateLimiter rateLimiter;

    public CodeController(ObjectMapper mapper, RateLimiter rateLimiter) {
        this.mapper = mapper;
        this.rateLimiter = rateLimiter;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(6))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public record RunRequest(
            @NotBlank @Size(max = 20000) String sourceCode,
            @NotBlank @Size(max = 30) String language,
            @Size(max = 8000) String stdin) {}

    @PostMapping("/run")
    public Map<String, Object> run(@Valid @RequestBody RunRequest input, HttpServletRequest request) {
        long userId = AuthInterceptor.uid(request);
        if (!rateLimiter.allow("code-run:" + userId, 30)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Code-run limit reached. Please wait a minute and try again.");
        }

        Integer languageId = LANGUAGE_IDS.get(input.language());
        if (languageId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose Java, Python 3, C++17 or JavaScript.");
        }
        if (input.sourceCode() == null || input.sourceCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write some code before running it.");
        }

        try {
            ObjectNode payload = mapper.createObjectNode();
            payload.put("source_code", input.sourceCode());
            payload.put("language_id", languageId);
            if ("C++17".equals(input.language())) {
                payload.put("compiler_options", "-std=c++17");
            }
            payload.put("stdin", input.stdin() == null ? "" : input.stdin());
            payload.put("cpu_time_limit", 2.0);
            payload.put("cpu_extra_time", 0.5);
            payload.put("wall_time_limit", 6.0);
            payload.put("memory_limit", 128000);
            payload.put("stack_limit", 64000);
            payload.put("max_processes_and_or_threads", 30);
            payload.put("max_file_size", 1024);
            payload.put("enable_network", false);

            JsonNode created = send("POST", JUDGE0 + "/submissions/?base64_encoded=false&wait=false", payload);
            String token = created.path("token").asText("");
            if (token.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The code runner did not return a submission ID.");
            }

            JsonNode result = null;
            for (int attempt = 0; attempt < 30; attempt++) {
                Thread.sleep(500);
                result = send("GET", JUDGE0 + "/submissions/" + token
                        + "?base64_encoded=false&fields=stdout,stderr,compile_output,message,exit_code,status,time,memory", null);
                int statusId = result.path("status").path("id").asInt(0);
                if (statusId != 1 && statusId != 2) break;
            }

            if (result == null) {
                throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "The code runner did not return a result.");
            }

            JsonNode status = result.path("status");
            String statusText = status.path("description").asText("Unknown status");
            int statusId = status.path("id").asInt(0);
            boolean completed = statusId != 1 && statusId != 2;
            boolean accepted = statusId == 3 && result.path("exit_code").asInt(-1) == 0;

            return Map.of(
                    "success", accepted,
                    "completed", completed,
                    "status", statusText,
                    "stdout", safeText(result.path("stdout")),
                    "stderr", safeText(result.path("stderr")),
                    "compileOutput", safeText(result.path("compile_output")),
                    "message", safeText(result.path("message")),
                    "exitCode", result.path("exit_code").isNumber() ? result.path("exit_code").asInt() : -1,
                    "time", safeText(result.path("time")),
                    "memory", safeText(result.path("memory"))
            );
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Code execution was interrupted. Please run it again.");
        } catch (java.net.http.HttpTimeoutException ex) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "The code runner timed out. Try again with a smaller test.");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Could not reach the online code runner. Check your internet connection and try again.");
        }
    }

    private JsonNode send(String method, String url, JsonNode body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("Accept", "application/json");
        if ("POST".equals(method)) {
            builder.header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
        } else {
            builder.GET();
        }
        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String detail = "";
            try { detail = mapper.readTree(response.body()).path("error").asText(""); }
            catch (Exception ignored) { }
            if (detail.isBlank()) detail = "HTTP " + response.statusCode();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Code runner error: " + detail);
        }
        return mapper.readTree(response.body());
    }

    private static String safeText(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) return "";
        return node.asText();
    }
}
