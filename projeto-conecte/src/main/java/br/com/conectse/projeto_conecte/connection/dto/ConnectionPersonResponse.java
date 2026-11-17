package br.com.conectse.projeto_conecte.connection.dto;

import java.util.UUID;
import br.com.conectse.projeto_conecte.model.enums.UserRole;

public record ConnectionPersonResponse(
		UUID id,
		UserRole role,
		String displayName,
		String headline,
		String city,
		String photoPath) {
}
