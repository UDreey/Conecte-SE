package br.com.conectse.projeto_conecte.dto.profile;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

public record ExperienceRequest(
		@NotBlank @Size(max = 120) String role,
		@Size(max = 120) String organization,
		@NotNull @PastOrPresent LocalDate startDate,
		@PastOrPresent LocalDate endDate,
		@Size(max = 500) String description) {

	@JsonIgnore
	@AssertTrue(message = "A data final deve ser igual ou posterior à data inicial.")
	public boolean isDateRangeValid() {
		return endDate == null || startDate == null || !endDate.isBefore(startDate);
	}
}
