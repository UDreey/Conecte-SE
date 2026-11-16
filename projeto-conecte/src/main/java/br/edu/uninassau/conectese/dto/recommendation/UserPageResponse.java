package br.edu.uninassau.conectese.dto.recommendation;

import java.time.Instant;
import java.util.List;

public record UserPageResponse(
		List<UserCardResponse> content,
		long totalElements,
		int page,
		int size,
		Instant updatedAt) {
}
