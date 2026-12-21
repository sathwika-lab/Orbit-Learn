package com.orbit.learn;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Allows only N requests per minute per client. In-memory: fine for 1 server, use Redis when you run many servers. */
@Component
public class RateLimiter {

    private final int limit;
    private final Map<String, Deque<Long>> hits = new HashMap<>();

    public RateLimiter(@Value("${orbit.rate-limit.per-minute}") int limit) {
        this.limit = limit;
    }

    public synchronized boolean allow(String key) {
        return allow(key, limit);
    }

    /** Allows a dedicated limit for features such as code execution without changing chat limits. */
    public synchronized boolean allow(String key, int maxPerMinute) {
        long now = System.currentTimeMillis();
        Deque<Long> q = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        while (!q.isEmpty() && now - q.peekFirst() > 60_000) {
            q.pollFirst();
        }
        if (q.size() >= maxPerMinute) {
            return false;
        }
        q.addLast(now);
        return true;
    }
}
