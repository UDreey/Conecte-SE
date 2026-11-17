package br.com.conectse.projeto_conecte.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import br.com.conectse.projeto_conecte.exception.ApiException;

class LoginRateLimiterTest {

	private final LoginRateLimiter rateLimiter = new LoginRateLimiter(
			Clock.fixed(Instant.parse("2026-11-16T12:00:00Z"), ZoneOffset.UTC));

	@Test
	void blocksAfterFiveFailedAttemptsForTheSameClientAndEmail() {
		for (int attempt = 0; attempt < 5; attempt++) {
			rateLimiter.check("127.0.0.1:person@example.com");
			rateLimiter.recordFailure("127.0.0.1:person@example.com");
		}

		assertThatThrownBy(() -> rateLimiter.check("127.0.0.1:person@example.com"))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("Muitas tentativas");
	}

	@Test
	void keepsRateLimitSeparateForOtherClients() {
		for (int attempt = 0; attempt < 5; attempt++) {
			rateLimiter.check("127.0.0.1:person@example.com");
			rateLimiter.recordFailure("127.0.0.1:person@example.com");
		}

		rateLimiter.check("127.0.0.2:person@example.com");
	}
}
