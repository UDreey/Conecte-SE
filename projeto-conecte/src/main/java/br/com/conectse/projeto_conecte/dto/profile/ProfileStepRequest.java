package br.com.conectse.projeto_conecte.dto.profile;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record ProfileStepRequest(
		@NotBlank @Size(max = 80) String displayName,
		@NotNull @Past LocalDate birthDate,
		@NotNull Long cityId,
		@Size(max = 120) String headline,
		@Size(max = 300) String bio) {
}
