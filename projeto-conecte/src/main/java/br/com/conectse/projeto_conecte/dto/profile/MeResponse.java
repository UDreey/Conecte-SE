package br.com.conectse.projeto_conecte.dto.profile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import br.com.conectse.projeto_conecte.model.enums.UserRole;

public record MeResponse(
		UUID id,
		String fullName,
		String email,
		UserRole role,
		short onboardingStep,
		boolean onboardingCompleted,
		String termsVersion,
		Profile profile,
		List<String> areas,
		List<String> skills,
		List<String> goals) {

	public record Profile(
			String displayName,
			LocalDate birthDate,
			Long cityId,
			String city,
			String stateCode,
			String headline,
			String bio,
			String photoPath,
			String needsDescription) {
	}
}
