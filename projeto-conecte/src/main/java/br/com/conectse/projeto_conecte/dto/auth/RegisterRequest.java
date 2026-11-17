package br.com.conectse.projeto_conecte.dto.auth;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import br.com.conectse.projeto_conecte.model.enums.UserRole;

public record RegisterRequest(
		@NotBlank @Size(max = 160) String fullName,
		@NotBlank @Email @Size(max = 254) String email,
		@NotBlank @Size(min = 8, max = 72) String password,
		@NotBlank String passwordConfirmation,
		@AssertTrue(message = "É necessário aceitar os termos e a política de privacidade.") boolean termsAccepted,
		@NotBlank @Size(max = 40) String termsVersion,
		@NotNull UserRole role) {

	@JsonIgnore
	@AssertTrue(message = "A confirmação da senha não corresponde.")
	public boolean isPasswordConfirmationValid() {
		return Objects.equals(password, passwordConfirmation);
	}
}
