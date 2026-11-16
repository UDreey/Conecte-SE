package br.edu.uninassau.conectese.dto.recommendation;

import java.util.List;
import java.util.UUID;

public record UserCardResponse(
		UUID id,
		String displayName,
		String headline,
		String city,
		String photoPath,
		List<String> featuredSkills,
		String miniBio,
		int compatibility,
		boolean favorited) {
}
