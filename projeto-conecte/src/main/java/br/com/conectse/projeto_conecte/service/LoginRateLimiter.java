package br.com.conectse.projeto_conecte.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import br.com.conectse.projeto_conecte.exception.ApiException;

@Component
public class LoginRateLimiter {

	private static final int MAX_ATTEMPTS = 5;
	private static final Duration WINDOW = Duration.ofMinutes(15);
	private static final int MAX_ENTRIES = 10_000;

	private final Clock clock;
	private final Map<String, AttemptWindow> attempts = new HashMap<>();

	public LoginRateLimiter(Clock clock) {
		this.clock = clock;
	}

	public synchronized void check(String key) {
		AttemptWindow window = currentWindow(key);
		if (window.count() >= MAX_ATTEMPTS) {
			throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "LOGIN_RATE_LIMITED",
					"Muitas tentativas de acesso. Aguarde 15 minutos e tente novamente.");
		}
	}

	public synchronized void recordFailure(String key) {
		AttemptWindow window = currentWindow(key);
		attempts.put(key, new AttemptWindow(window.startedAt(), window.count() + 1));
		pruneExpired();
	}

	public synchronized void recordSuccess(String key) {
		attempts.remove(key);
	}

	private AttemptWindow currentWindow(String key) {
		Instant now = clock.instant();
		AttemptWindow window = attempts.get(key);
		if (window == null || !window.startedAt().plus(WINDOW).isAfter(now)) {
			window = new AttemptWindow(now, 0);
			attempts.put(key, window);
		}
		pruneExpired();
		return window;
	}

	private void pruneExpired() {
		Instant cutoff = clock.instant().minus(WINDOW);
		Iterator<Map.Entry<String, AttemptWindow>> iterator = attempts.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<String, AttemptWindow> entry = iterator.next();
			if (entry.getValue().startedAt().isBefore(cutoff)) {
				iterator.remove();
			}
		}
		while (attempts.size() > MAX_ENTRIES) {
			Map.Entry<String, AttemptWindow> oldest = attempts.entrySet().stream()
					.min(java.util.Map.Entry.comparingByValue(
							java.util.Comparator.comparing(AttemptWindow::startedAt)))
					.orElseThrow();
			attempts.remove(oldest.getKey());
		}
	}

	private record AttemptWindow(Instant startedAt, int count) {
	}
}
