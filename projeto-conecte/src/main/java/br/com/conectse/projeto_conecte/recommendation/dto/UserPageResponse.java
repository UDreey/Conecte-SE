package br.com.conectse.projeto_conecte.recommendation.dto;

import java.time.Instant;
import java.util.List;

public record UserPageResponse(
		List<UserCardResponse> content,
		long totalElements,
		int page,
		int size,
		Instant updatedAt) {
}
