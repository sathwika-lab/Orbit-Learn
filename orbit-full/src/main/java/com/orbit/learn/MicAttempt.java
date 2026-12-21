package com.orbit.learn;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "mic_attempts")
public class MicAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @JsonIgnore public Long userId;
    @Column(length = 300) public String sentence;
    public int score;
    public Instant createdAt = Instant.now();
}
