package br.com.conectse.projeto_conecte.service;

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
import br.com.conectse.projeto_conecte.ai.AiClient;
import br.com.conectse.projeto_conecte.ai.AiProviderException;
import br.com.conectse.projeto_conecte.ai.AiRateLimiter;
import br.com.conectse.projeto_conecte.dto.ai.CompatibilityExplanationResponse;
import br.com.conectse.projeto_conecte.recommendation.dto.CompatibilityResult;
import br.com.conectse.projeto_conecte.recommendation.service.CompatibilityCalculator;
import br.com.conectse.projeto_conecte.model.entity.AiInteractionEntity;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.model.entity.UserProfileEntity;
import br.com.conectse.projeto_conecte.model.enums.UserRole;
import br.com.conectse.projeto_conecte.repository.AiInteractionRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;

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
