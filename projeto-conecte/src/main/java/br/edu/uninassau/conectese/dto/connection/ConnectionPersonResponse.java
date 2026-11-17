package br.edu.uninassau.conectese.dto.connection;

import java.util.UUID;
import br.edu.uninassau.conectese.model.enums.UserRole;

public record ConnectionPersonResponse(
		UUID id,
		UserRole role,
		String displayName,
		String headline,
		String city,
		String photoPath) {
}
