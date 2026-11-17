package br.com.conectse.projeto_conecte.recommendation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.Test;
import br.com.conectse.projeto_conecte.model.entity.AreaEntity;
import br.com.conectse.projeto_conecte.model.entity.CityEntity;
import br.com.conectse.projeto_conecte.model.entity.GoalEntity;
import br.com.conectse.projeto_conecte.model.entity.SkillEntity;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.model.entity.UserProfileEntity;

class V1CompatibilityCalculatorTest {

	@Test
	void explainsScoreFromSharedAreaSkillComplementaryGoalAndCity() {
		UserEntity first = user(
				Set.of(area("Educação")),
				Set.of(skill("Mentoria", "mentoria")),
				Set.of(goal("Aprender algo novo")),
				10L);
		UserEntity second = user(
				Set.of(area("Educação")),
				Set.of(skill("Mentoria", "mentoria")),
				Set.of(),
				10L);

		var result = new V1CompatibilityCalculator().calculate(first, second);

		assertThat(result.score()).isEqualTo(90);
		assertThat(result.sharedAreas()).containsExactly("Educação");
		assertThat(result.sharedSkills()).containsExactly("Mentoria");
		assertThat(result.complementaryInterests()).isNotEmpty();
	}

	private UserEntity user(
			Set<AreaEntity> areas, Set<SkillEntity> skills, Set<GoalEntity> goals, Long cityId) {
		UserEntity user = mock(UserEntity.class);
		UserProfileEntity profile = mock(UserProfileEntity.class);
		CityEntity city = mock(CityEntity.class);
		when(city.getId()).thenReturn(cityId);
		when(profile.getCity()).thenReturn(city);
		when(user.getProfile()).thenReturn(profile);
		when(user.getAreas()).thenReturn(areas);
		when(user.getSkills()).thenReturn(skills);
		when(user.getGoals()).thenReturn(goals);
		return user;
	}

	private AreaEntity area(String name) {
		AreaEntity area = mock(AreaEntity.class);
		when(area.getName()).thenReturn(name);
		return area;
	}

	private SkillEntity skill(String name, String normalizedName) {
		SkillEntity skill = mock(SkillEntity.class);
		when(skill.getName()).thenReturn(name);
		when(skill.getNormalizedName()).thenReturn(normalizedName);
		return skill;
	}

	private GoalEntity goal(String name) {
		GoalEntity goal = mock(GoalEntity.class);
		when(goal.getName()).thenReturn(name);
		return goal;
	}
}
