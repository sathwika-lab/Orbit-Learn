package com.orbit.learn;

import jakarta.persistence.*;
import java.time.Instant;

/** Login session. We store only a hash of the token, never the token itself. */
@Entity
@Table(name = "user_sessions")
public class UserSession {
    @Id public String tokenHash;
    public Long userId;
    public Instant expiresAt;

    public UserSession() {}
    public UserSession(String tokenHash, Long userId, Instant expiresAt) {
        this.tokenHash = tokenHash; this.userId = userId; this.expiresAt = expiresAt;
    }
}
