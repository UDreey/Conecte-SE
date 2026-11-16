package br.edu.uninassau.conectese.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import br.edu.uninassau.conectese.dto.profile.ProfileStepRequest;
import br.edu.uninassau.conectese.exception.ApiException;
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
}
