package br.com.conectse.projeto_conecte.dto.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class RegisterRequestTest {

	@Test
	void roleIsRequiredWhenRegistering() {
		RegisterRequest request = new RegisterRequest(
				"Pessoa de Teste",
				"pessoa@example.com",
				"SenhaSegura123",
				"SenhaSegura123",
				true,
				"v1",
				null);

		try (var validatorFactory = Validation.buildDefaultValidatorFactory()) {
			Validator validator = validatorFactory.getValidator();
			Set<String> fields = validator.validate(request).stream()
					.map(violation -> violation.getPropertyPath().toString())
					.collect(java.util.stream.Collectors.toSet());

			assertThat(fields).contains("role");
		}
	}
}
