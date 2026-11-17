package br.edu.uninassau.conectese.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import br.edu.uninassau.conectese.dto.profile.NeedsStepRequest;
import br.edu.uninassau.conectese.dto.profile.ProfileStepRequest;
import br.edu.uninassau.conectese.dto.profile.SkillsStepRequest;
import br.edu.uninassau.conectese.exception.ApiException;
import br.edu.uninassau.conectese.model.entity.UserEntity;
import br.edu.uninassau.conectese.model.enums.UserRole;
import br.edu.uninassau.conectese.repository.AreaRepository;
import br.edu.uninassau.conectese.repository.CityRepository;
import br.edu.uninassau.conectese.repository.GoalRepository;
import br.edu.uninassau.conectese.repository.SkillRepository;
import br.edu.uninassau.conectese.repository.UserProfileRepository;
import br.edu.uninassau.conectese.repository.UserRepository;

class OnboardingServiceTest {

	private final UserRepository userRepository = mock(UserRepository.class);
	private final UserProfileRepository profileRepository = mock(UserProfileRepository.class);
	private final CityRepository cityRepository = mock(CityRepository.class);
	private final AreaRepository areaRepository = mock(AreaRepository.class);
	private final SkillRepository skillRepository = mock(SkillRepository.class);
	private final GoalRepository goalRepository = mock(GoalRepository.class);
	private final OnboardingService service = new OnboardingServiceImpl(
			userRepository,
			profileRepository,
			cityRepository,
			areaRepository,
			skillRepository,
			goalRepository,
			Clock.fixed(Instant.parse("2026-11-16T12:00:00Z"), ZoneOffset.UTC),
			mock(ContentModerationService.class),
			50);

	@Test
	void rejectsProfileWhenUserIsYoungerThanConfiguredMinimumAge() {
		ProfileStepRequest request = new ProfileStepRequest(
				"Pessoa", LocalDate.of(1977, 11, 17), 1L, null, null);

		assertThatThrownBy(() -> service.updateProfile(java.util.UUID.randomUUID(), request))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("pelo menos 50 anos");

		verifyNoInteractions(userRepository, profileRepository, cityRepository);
	}

	@Test
	void clientsCannotSubmitProfessionalSkills() {
		UUID userId = UUID.randomUUID();
		UserEntity client = mock(UserEntity.class);
		when(userRepository.findByIdAndDeletedAtIsNull(userId)).thenReturn(Optional.of(client));
		when(client.getRole()).thenReturn(UserRole.CLIENTE);

		assertThatThrownBy(() -> service.updateSkills(
				userId, new SkillsStepRequest(List.of(1L), List.of(), List.of())))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("Somente profissionais");

		verifyNoInteractions(profileRepository, areaRepository, skillRepository);
	}

	@Test
	void professionalsCannotSubmitClientLearningGoals() {
		UUID userId = UUID.randomUUID();
		UserEntity professional = mock(UserEntity.class);
		when(userRepository.findByIdAndDeletedAtIsNull(userId)).thenReturn(Optional.of(professional));
		when(professional.getRole()).thenReturn(UserRole.PROFISSIONAL);

		assertThatThrownBy(() -> service.updateNeeds(
				userId, new NeedsStepRequest(List.of(1L), null)))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("Somente clientes");

		verifyNoInteractions(profileRepository, goalRepository);
	}
}
