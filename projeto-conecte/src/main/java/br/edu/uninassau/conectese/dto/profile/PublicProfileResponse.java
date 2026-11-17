package br.edu.uninassau.conectese.dto.profile;

import java.util.List;
import java.util.UUID;
import br.edu.uninassau.conectese.model.enums.UserRole;

public record PublicProfileResponse(
		UUID id,
		UserRole role,
		String displayName,
		String headline,
		String city,
		String stateCode,
		String photoPath,
		String bio,
		boolean online,
		int compatibility,
		String connectionStatus,
		long totalConnections,
		int yearsOfExperience,
		List<String> areas,
		List<String> skills,
		List<String> sharedInterests) {
}
