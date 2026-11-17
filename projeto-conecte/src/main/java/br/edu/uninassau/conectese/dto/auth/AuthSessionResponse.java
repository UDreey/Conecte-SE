package br.edu.uninassau.conectese.dto.auth;

import java.util.UUID;
import br.edu.uninassau.conectese.model.enums.UserRole;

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
