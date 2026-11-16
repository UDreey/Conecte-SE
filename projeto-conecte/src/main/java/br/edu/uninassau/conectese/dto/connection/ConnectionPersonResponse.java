package br.edu.uninassau.conectese.dto.connection;

import java.util.UUID;

public record ConnectionPersonResponse(
		UUID id,
		String displayName,
		String headline,
		String city,
		String photoPath) {
}
