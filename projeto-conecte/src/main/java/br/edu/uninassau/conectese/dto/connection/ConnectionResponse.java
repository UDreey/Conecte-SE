package br.edu.uninassau.conectese.dto.connection;

import java.time.Instant;
import java.util.UUID;

import br.edu.uninassau.conectese.model.enums.ConnectionStatus;

public record ConnectionResponse(
		UUID id,
		ConnectionStatus status,
		String message,
		Instant createdAt,
		ConnectionPersonResponse person) {
}
