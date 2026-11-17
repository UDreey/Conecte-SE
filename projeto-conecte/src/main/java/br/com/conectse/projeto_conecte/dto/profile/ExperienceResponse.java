package br.com.conectse.projeto_conecte.dto.profile;

import java.time.LocalDate;
import java.util.UUID;

public record ExperienceResponse(
		UUID id,
		String role,
		String organization,
		LocalDate startDate,
		LocalDate endDate,
		String description) {
}
