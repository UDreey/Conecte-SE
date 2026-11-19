package br.com.conectse.projeto_conecte.dto.message;

import java.util.List;

public record ConversationPageResponse(
		List<ConversationResponse> content,
		long totalElements,
		int page,
		int size) {
}
