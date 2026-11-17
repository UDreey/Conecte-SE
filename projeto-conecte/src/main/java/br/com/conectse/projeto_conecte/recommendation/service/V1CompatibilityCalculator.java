package br.com.conectse.projeto_conecte.recommendation.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import br.com.conectse.projeto_conecte.recommendation.dto.CompatibilityResult;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;

@Component
public class V1CompatibilityCalculator implements CompatibilityCalculator {

	private static final Map<String, Set<String>> COMPLEMENTARY_SKILLS = Map.of(
			"Aprender algo novo", Set.of("mentoria", "comunicação"),
			"Esclarecer dúvidas", Set.of("mentoria", "comunicação"),
			"Desenvolver projetos", Set.of("gestão de projetos", "criatividade", "liderança"),
			"Encontrar oportunidades", Set.of("empreendedorismo", "liderança", "mentoria"));

	@Override
	public CompatibilityResult calculate(UserEntity first, UserEntity second) {
		List<String> sharedAreas = intersection(
				first.getAreas().stream().map(area -> area.getName()).collect(Collectors.toSet()),
				second.getAreas().stream().map(area -> area.getName()).collect(Collectors.toSet()));
		List<String> sharedSkills = intersection(
				first.getSkills().stream().map(skill -> skill.getName()).collect(Collectors.toSet()),
				second.getSkills().stream().map(skill -> skill.getName()).collect(Collectors.toSet()));
		List<String> complementary = complementaryInterests(first, second);

		int areaPoints = proportionalPoints(sharedAreas.size(), first.getAreas().size(), second.getAreas().size(), 30);
		int skillPoints = proportionalPoints(sharedSkills.size(), first.getSkills().size(), second.getSkills().size(), 40);
		int goalPoints = Math.min(20, complementary.size() * 10);
		boolean sameCity = first.getProfile().getCity().getId().equals(second.getProfile().getCity().getId());
		int score = Math.min(100, areaPoints + skillPoints + goalPoints + (sameCity ? 10 : 0));
		if (sameCity) {
			complementary = java.util.stream.Stream.concat(
					complementary.stream(), java.util.stream.Stream.of("Vocês moram na mesma cidade.")).toList();
		}
		return new CompatibilityResult(score, sharedAreas, sharedSkills, complementary);
	}

	private int proportionalPoints(int matches, int firstSize, int secondSize, int maximum) {
		int denominator = Math.max(firstSize, secondSize);
		return denominator == 0 ? 0 : (int) Math.round((double) matches * maximum / denominator);
	}

	private List<String> complementaryInterests(UserEntity first, UserEntity second) {
		Set<String> firstSkills = normalizedSkills(first);
		Set<String> secondSkills = normalizedSkills(second);
		return java.util.stream.Stream.concat(
				first.getGoals().stream()
						.filter(goal -> matchesGoal(goal.getName(), secondSkills))
						.map(goal -> goal.getName() + " combina com o conhecimento que a outra pessoa oferece."),
				second.getGoals().stream()
						.filter(goal -> matchesGoal(goal.getName(), firstSkills))
						.map(goal -> goal.getName() + " combina com o conhecimento que a outra pessoa oferece."))
				.distinct()
				.sorted()
				.limit(2)
				.toList();
	}

	private boolean matchesGoal(String goal, Set<String> skills) {
		return COMPLEMENTARY_SKILLS.getOrDefault(goal, Set.of()).stream()
				.anyMatch(skills::contains);
	}

	private Set<String> normalizedSkills(UserEntity user) {
		return user.getSkills().stream()
				.map(skill -> skill.getNormalizedName())
				.collect(Collectors.toSet());
	}

	private List<String> intersection(Set<String> first, Set<String> second) {
		return first.stream().filter(second::contains).sorted().toList();
	}
}
