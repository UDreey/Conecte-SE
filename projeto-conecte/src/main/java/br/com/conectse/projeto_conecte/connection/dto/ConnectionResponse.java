package br.com.conectse.projeto_conecte.connection.dto;

import java.time.Instant;
import java.util.UUID;

import br.com.conectse.projeto_conecte.connection.domain.ConnectionStatus;

public record ConnectionResponse(
		UUID id,
		ConnectionStatus status,
		String message,
		Instant createdAt,
		ConnectionPersonResponse person) {
}
