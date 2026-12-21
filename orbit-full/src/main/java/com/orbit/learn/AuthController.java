package com.orbit.learn;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AuthController {

    public record EmailIn(@NotBlank @Size(max = 254) String email) {}

    public record VerifyIn(@NotBlank @Size(max = 254) String email,
                           @NotBlank @Size(min = 6, max = 6) String code,
                           @Size(max = 60) String name) {}

    private final AuthService auth;
    private final RateLimiter perEmail = new RateLimiter(3);    // 3 codes per minute per email
    private final RateLimiter perIp = new RateLimiter(20);      // 20 per minute per network

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/api/auth/send-otp")
    public Map<String, String> send(@Valid @RequestBody EmailIn in, HttpServletRequest r) {
        return issueCode(in, r, false);
    }

    @PostMapping("/api/auth/resend-otp")
    public Map<String, String> resend(@Valid @RequestBody EmailIn in, HttpServletRequest r) {
        return issueCode(in, r, true);
    }

    private Map<String, String> issueCode(EmailIn in, HttpServletRequest r, boolean resend) {
        String email = AuthService.normalize(in.email());
        if (!perEmail.allow(email) || !perIp.allow(r.getRemoteAddr())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too many codes requested. Please wait a minute before trying again.");
        }
        boolean deliveredByEmail = auth.sendOtp(email);
        String emailMessage = resend ? "A new login code was sent to your email." :
                "A login code was sent to your email.";
        String terminalMessage = resend ? "Email settings are missing. The new test code was printed in the VS Code terminal." :
                "Email settings are missing. The test code was printed in the VS Code terminal.";
        return Map.of("status", resend ? "resent" : "sent",
                "delivery", deliveredByEmail ? "email" : "terminal",
                "message", deliveredByEmail ? emailMessage : terminalMessage);
    }

    @PostMapping("/api/auth/verify")
    public Map<String, Object> verify(@Valid @RequestBody VerifyIn in) {
        return auth.verify(AuthService.normalize(in.email()), in.code(), in.name());
    }

    @PostMapping("/api/auth/logout")
    public Map<String, String> logout(HttpServletRequest r) {
        auth.logout(r.getHeader("Authorization"));
        return Map.of("status", "ok");
    }

    @GetMapping("/api/me")
    public Map<String, String> me(HttpServletRequest r) {
        return auth.me(AuthInterceptor.uid(r));
    }
}
