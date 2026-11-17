package br.com.conectse.projeto_conecte.ai;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import br.com.conectse.projeto_conecte.exception.ApiException;

@Component
public class AiRateLimiter {

	private static final int LIMIT = 20;
	private static final Duration WINDOW = Duration.ofHours(1);

	private final Clock clock;
	private final Map<UUID, ArrayDeque<Instant>> calls = new HashMap<>();

	public AiRateLimiter(Clock clock) {
		this.clock = clock;
	}

	public synchronized void checkAndRecord(UUID userId) {
		Instant cutoff = clock.instant().minus(WINDOW);
		ArrayDeque<Instant> userCalls = calls.computeIfAbsent(userId, key -> new ArrayDeque<>());
		while (!userCalls.isEmpty() && !userCalls.peekFirst().isAfter(cutoff)) {
			userCalls.removeFirst();
		}
		if (userCalls.size() >= LIMIT) {
			throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "AI_RATE_LIMITED",
					"Você atingiu o limite de sugestões. Tente novamente mais tarde.");
		}
		userCalls.addLast(clock.instant());
	}
}
