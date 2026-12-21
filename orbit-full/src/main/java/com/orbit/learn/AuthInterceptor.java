package com.orbit.learn;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Blocks every /api request that does not carry a valid login token. */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final SessionRepo sessions;

    public AuthInterceptor(SessionRepo sessions) {
        this.sessions = sessions;
    }

    public static long uid(HttpServletRequest r) {
        return (Long) r.getAttribute("userId");
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer ")) {
            Optional<UserSession> s = sessions.findById(Hashing.sha256(h.substring(7)));
            if (s.isPresent() && s.get().expiresAt.isAfter(Instant.now())) {
                req.setAttribute("userId", s.get().userId);
                return true;
            }
        }
        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
}
