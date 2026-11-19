package br.com.conectse.projeto_conecte.connection.dto;

import java.util.List;

public record ConnectionPageResponse(
		List<ConnectionResponse> content,
		long totalElements,
		int page,
		int size) {
}
