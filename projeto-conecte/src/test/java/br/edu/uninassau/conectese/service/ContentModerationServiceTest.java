package br.edu.uninassau.conectese.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import br.edu.uninassau.conectese.exception.ApiException;

class ContentModerationServiceTest {

	@Test
	void blocksConfiguredTermsWithoutCaseOrAccentSensitivity() {
		ContentModerationService service = new ContentModerationService("violência gráfica");

		assertThatThrownBy(() -> service.requireAllowed("Conteúdo de VIOLENCIA GRAFICA"))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("não pode ser publicado");
	}
}
