package br.com.conectse.projeto_conecte.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import br.com.conectse.projeto_conecte.exception.ApiException;

class ContentModerationServiceTest {

	@Test
	void blocksConfiguredTermsWithoutCaseOrAccentSensitivity() {
		ContentModerationService service = new ContentModerationService("violência gráfica");

		assertThatThrownBy(() -> service.requireAllowed("Conteúdo de VIOLENCIA GRAFICA"))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("não pode ser publicado");
	}
}
