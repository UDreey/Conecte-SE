package br.com.conectse.projeto_conecte.dto.profile;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record SkillsStepRequest(
		@NotEmpty @Size(max = 6) List<Long> areaIds,
		@Size(max = 30) List<Long> skillIds,
		@Size(max = 20) List<@Size(max = 100) String> customSkills) {
}
