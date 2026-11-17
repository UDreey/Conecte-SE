package br.com.conectse.projeto_conecte.recommendation.dto;

import java.util.List;
import java.util.UUID;
import br.com.conectse.projeto_conecte.model.enums.UserRole;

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
