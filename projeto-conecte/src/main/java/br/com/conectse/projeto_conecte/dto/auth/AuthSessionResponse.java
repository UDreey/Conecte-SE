package br.com.conectse.projeto_conecte.dto.auth;

import java.util.UUID;
import br.com.conectse.projeto_conecte.model.enums.UserRole;

public record AuthSessionResponse(
		String accessToken,
		String refreshToken,
		String tokenType,
		long expiresIn,
		UUID userId,
		UserRole role,
		short onboardingStep,
		boolean onboardingCompleted) {
}
