package br.edu.uninassau.conectese.dto.profile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MeResponse(
		UUID id,
		String fullName,
		String email,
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
