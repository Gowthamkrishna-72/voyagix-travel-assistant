package com.travelassistant.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory sliding-window rate limiter to mitigate brute-force login and registration abuse.
 */
@Component
public class LoginRateLimiter {
	private static final int MAX_ATTEMPTS = 10;
	private static final long WINDOW_SECONDS = 300; // 5 minutes

	private final ConcurrentHashMap<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

	public boolean isBlocked(String key) {
		long cutoff = Instant.now().getEpochSecond() - WINDOW_SECONDS;
		Deque<Long> q = attempts.get(key);
		if (q == null) {
			return false;
		}
		synchronized (q) {
			while (!q.isEmpty() && q.peekFirst() < cutoff) {
				q.pollFirst();
			}
			return q.size() >= MAX_ATTEMPTS;
		}
	}

	public void recordAttempt(String key) {
		long now = Instant.now().getEpochSecond();
		long cutoff = now - WINDOW_SECONDS;
		Deque<Long> q = attempts.computeIfAbsent(key, k -> new ArrayDeque<>());
		synchronized (q) {
			while (!q.isEmpty() && q.peekFirst() < cutoff) {
				q.pollFirst();
			}
			q.addLast(now);
		}
	}

	public void reset(String key) {
		attempts.remove(key);
	}
}
