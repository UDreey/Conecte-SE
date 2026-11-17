package br.edu.uninassau.conectese.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import br.edu.uninassau.conectese.ai.AiClient;
import br.edu.uninassau.conectese.ai.AiProviderException;
import br.edu.uninassau.conectese.ai.AiRateLimiter;
import br.edu.uninassau.conectese.dto.ai.CompatibilityExplanationResponse;
import br.edu.uninassau.conectese.dto.recommendation.CompatibilityResult;
import br.edu.uninassau.conectese.model.entity.AiInteractionEntity;
import br.edu.uninassau.conectese.model.entity.UserEntity;
import br.edu.uninassau.conectese.model.entity.UserProfileEntity;
import br.edu.uninassau.conectese.model.enums.UserRole;
import br.edu.uninassau.conectese.repository.AiInteractionRepository;
import br.edu.uninassau.conectese.repository.UserRepository;

class AiServiceImplTest {

	@Test
	void explainsCompatibilityWithDeterministicFallbackWhenProviderIsUnavailable() {
		UUID viewerId = UUID.randomUUID();
		UUID targetId = UUID.randomUUID();
		UserEntity viewer = user(viewerId, "Maria");
		UserEntity target = user(targetId, "Ana");
		when(viewer.getRole()).thenReturn(UserRole.CLIENTE);
		when(target.getRole()).thenReturn(UserRole.PROFISSIONAL);
		UserRepository userRepository = mock(UserRepository.class);
		when(userRepository.findByIdAndDeletedAtIsNull(viewerId))
				.thenReturn(Optional.of(viewer));
		when(userRepository.findProfilesForDiscovery(viewerId, UserRole.PROFISSIONAL))
				.thenReturn(List.of(target));
		AiClient aiClient = mock(AiClient.class);
		when(aiClient.complete(any(), any())).thenThrow(new AiProviderException("provider unavailable"));
		AiInteractionRepository interactionRepository = mock(AiInteractionRepository.class);
		CompatibilityCalculator calculator = mock(CompatibilityCalculator.class);
		when(calculator.calculate(viewer, target))
				.thenReturn(new CompatibilityResult(60, List.of("Educação"), List.of(), List.of()));
		Clock clock = Clock.fixed(Instant.parse("2026-11-16T12:00:00Z"), ZoneOffset.UTC);
		AiServiceImpl service = new AiServiceImpl(
				aiClient,
				new AiRateLimiter(clock),
				new ContentModerationService(""),
				userRepository,
				interactionRepository,
				calculator,
				clock,
				new ClassPathResource("prompts/compatibility-explanation.txt"),
				new ClassPathResource("prompts/connection-message-suggestion.txt"));

		CompatibilityExplanationResponse response = service.explainCompatibility(viewerId, targetId);

		assertThat(response.compatibility()).isEqualTo(60);
		assertThat(response.commonInterests()).containsExactly("Educação");
		assertThat(response.explanation()).contains("Educação");
		verify(interactionRepository).save(any(AiInteractionEntity.class));
	}

	private UserEntity user(UUID id, String displayName) {
		UserEntity user = mock(UserEntity.class);
		UserProfileEntity profile = mock(UserProfileEntity.class);
		when(user.getId()).thenReturn(id);
		when(user.getProfile()).thenReturn(profile);
		when(profile.getDisplayName()).thenReturn(displayName);
		when(user.getAreas()).thenReturn(Set.of());
		when(user.getSkills()).thenReturn(Set.of());
		when(user.getGoals()).thenReturn(Set.of());
		return user;
	}
}
