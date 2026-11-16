package br.edu.uninassau.conectese.dto.auth;

import java.util.UUID;

public record AuthSessionResponse(
		String accessToken,
		String refreshToken,
		String tokenType,
		long expiresIn,
		UUID userId,
		short onboardingStep,
		boolean onboardingCompleted) {
}
