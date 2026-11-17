package br.edu.uninassau.conectese.dto.recommendation;

import java.util.List;
import java.util.UUID;
import br.edu.uninassau.conectese.model.enums.UserRole;

public record UserCardResponse(
		UUID id,
		UserRole role,
		String displayName,
		String headline,
		String city,
		String photoPath,
		List<String> featuredSkills,
		String miniBio,
		int compatibility,
		boolean favorited) {
}
