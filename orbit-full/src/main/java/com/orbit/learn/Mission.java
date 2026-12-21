package com.orbit.learn;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "missions")
public class Mission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @JsonIgnore public Long userId;
    @Column(length = 80) public String category;
    @Column(length = 100) public String topicKey;
    @Column(length = 200) public String title;
    @Column(length = 1000) public String description;
    @Column(length = 5000) public String solution;
    public boolean done;
    public Instant createdAt = Instant.now();
}
