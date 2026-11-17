package br.com.conectse.projeto_conecte.recommendation.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.model.enums.UserRole;
import br.com.conectse.projeto_conecte.connection.repository.ConnectionRepository;
import br.com.conectse.projeto_conecte.repository.ExperienceRepository;
import br.com.conectse.projeto_conecte.repository.FavoriteRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;

class DiscoveryServiceTest {

	@Test
	void onlyClientsMayDiscoverProfessionals() {
		UUID professionalId = UUID.randomUUID();
		UserEntity professional = mock(UserEntity.class);
		UserRepository userRepository = mock(UserRepository.class);
		when(userRepository.findByIdAndDeletedAtIsNull(professionalId)).thenReturn(Optional.of(professional));
		when(professional.getRole()).thenReturn(UserRole.PROFISSIONAL);
		FavoriteRepository favoriteRepository = mock(FavoriteRepository.class);
		DiscoveryService service = new DiscoveryServiceImpl(
				userRepository,
				favoriteRepository,
				mock(ConnectionRepository.class),
				mock(ExperienceRepository.class),
				mock(CompatibilityCalculator.class),
				Clock.systemUTC());

		assertThatThrownBy(() -> service.recommendations(professionalId, null, null, null, null, 0, 12))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("Somente clientes");

		verifyNoInteractions(favoriteRepository);
	}
}
