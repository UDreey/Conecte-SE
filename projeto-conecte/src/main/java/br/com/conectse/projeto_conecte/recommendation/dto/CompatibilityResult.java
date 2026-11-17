package br.com.conectse.projeto_conecte.recommendation.dto;

import java.util.List;

public record CompatibilityResult(int score, List<String> sharedAreas, List<String> sharedSkills, List<String> complementaryInterests) {

	public List<String> reasons() {
		return java.util.stream.Stream.of(sharedAreas, sharedSkills, complementaryInterests)
				.flatMap(List::stream)
				.distinct()
				.toList();
	}
}
