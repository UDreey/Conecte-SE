package br.com.conectse.projeto_conecte.dto.profile;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record NeedsStepRequest(
		@NotEmpty @Size(max = 4) List<Long> goalIds,
		@Size(max = 400) String needsDescription) {
}
