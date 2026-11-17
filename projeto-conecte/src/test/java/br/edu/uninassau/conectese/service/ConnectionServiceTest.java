package br.edu.uninassau.conectese.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import br.edu.uninassau.conectese.exception.ApiException;
import br.edu.uninassau.conectese.model.entity.ConnectionEntity;
import br.edu.uninassau.conectese.model.entity.CityEntity;
import br.edu.uninassau.conectese.model.entity.UserEntity;
import br.edu.uninassau.conectese.model.entity.UserProfileEntity;
import br.edu.uninassau.conectese.model.enums.ConnectionStatus;
import br.edu.uninassau.conectese.model.enums.UserRole;
import br.edu.uninassau.conectese.repository.ConnectionRepository;
import br.edu.uninassau.conectese.repository.UserRepository;
import br.edu.uninassau.conectese.dto.connection.ConnectionRequest;

class ConnectionServiceTest {

	@Test
	void clientsCanRequestConnectionsWithProfessionals() {
		UUID requesterId = UUID.randomUUID();
		UUID professionalId = UUID.randomUUID();
		UserEntity client = mock(UserEntity.class);
		UserEntity professional = mock(UserEntity.class);
		UserProfileEntity profile = mock(UserProfileEntity.class);
		CityEntity city = mock(CityEntity.class);
		when(client.getId()).thenReturn(requesterId);
		when(client.getRole()).thenReturn(UserRole.CLIENTE);
		when(professional.getId()).thenReturn(professionalId);
		when(professional.getRole()).thenReturn(UserRole.PROFISSIONAL);
		when(professional.getProfile()).thenReturn(profile);
		when(profile.getDisplayName()).thenReturn("Profissional");
		when(profile.getCity()).thenReturn(city);
		when(city.getName()).thenReturn("Aracaju");
		ConnectionRepository connectionRepository = mock(ConnectionRepository.class);
		when(connectionRepository.findPair(requesterId, professionalId)).thenReturn(Optional.empty());
		when(connectionRepository.save(any(ConnectionEntity.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		UserRepository userRepository = mock(UserRepository.class);
		when(userRepository.findByIdAndDeletedAtIsNull(requesterId)).thenReturn(Optional.of(client));
		when(userRepository.findProfilesForDiscovery(requesterId, UserRole.PROFISSIONAL))
				.thenReturn(List.of(professional));
		ConnectionService service = new ConnectionServiceImpl(
				connectionRepository,
				userRepository,
				Clock.fixed(Instant.parse("2026-11-16T12:00:00Z"), ZoneOffset.UTC),
				new ContentModerationService(""));

		var response = service.request(requesterId, new ConnectionRequest(professionalId, null));

		assertThat(response.status()).isEqualTo(ConnectionStatus.PENDENTE);
		assertThat(response.person().role()).isEqualTo(UserRole.PROFISSIONAL);
		verify(connectionRepository).save(any(ConnectionEntity.class));
	}

	@Test
	void onlyReceiverMayAcceptPendingRequest() {
		UUID connectionId = UUID.randomUUID();
		UUID requesterId = UUID.randomUUID();
		UUID receiverId = UUID.randomUUID();
		ConnectionEntity connection = mock(ConnectionEntity.class);
		UserEntity requester = mock(UserEntity.class);
		UserEntity receiver = mock(UserEntity.class);
		when(connection.getStatus()).thenReturn(ConnectionStatus.PENDENTE);
		when(connection.getRequester()).thenReturn(requester);
		when(connection.getReceiver()).thenReturn(receiver);
		when(requester.getId()).thenReturn(requesterId);
		when(receiver.getId()).thenReturn(receiverId);
		ConnectionRepository connectionRepository = mock(ConnectionRepository.class);
		when(connectionRepository.findById(connectionId)).thenReturn(Optional.of(connection));
		ConnectionService service = new ConnectionServiceImpl(
				connectionRepository,
				mock(UserRepository.class),
				Clock.fixed(Instant.parse("2026-11-16T12:00:00Z"), ZoneOffset.UTC),
				new ContentModerationService(""));

		assertThatThrownBy(() -> service.accept(requesterId, connectionId))
				.isInstanceOf(ApiException.class)
				.satisfies(exception ->
						org.assertj.core.api.Assertions.assertThat(((ApiException) exception).getStatus())
								.isEqualTo(HttpStatus.FORBIDDEN));
	}

	@Test
	void onlyClientsMayRequestConnections() {
		UUID requesterId = UUID.randomUUID();
		UserEntity requester = mock(UserEntity.class);
		UserRepository userRepository = mock(UserRepository.class);
		when(userRepository.findByIdAndDeletedAtIsNull(requesterId)).thenReturn(Optional.of(requester));
		when(requester.getRole()).thenReturn(UserRole.PROFISSIONAL);
		ConnectionService service = new ConnectionServiceImpl(
				mock(ConnectionRepository.class),
				userRepository,
				Clock.systemUTC(),
				new ContentModerationService(""));

		assertThatThrownBy(() -> service.request(
				requesterId, new ConnectionRequest(UUID.randomUUID(), null)))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("Somente clientes");
	}

	@Test
	void onlyProfessionalsMayAcceptConnectionRequests() {
		UUID connectionId = UUID.randomUUID();
		UUID receiverId = UUID.randomUUID();
		ConnectionEntity connection = mock(ConnectionEntity.class);
		UserEntity receiver = mock(UserEntity.class);
		when(connection.getStatus()).thenReturn(ConnectionStatus.PENDENTE);
		when(connection.getReceiver()).thenReturn(receiver);
		when(receiver.getId()).thenReturn(receiverId);
		when(receiver.getRole()).thenReturn(UserRole.CLIENTE);
		ConnectionRepository connectionRepository = mock(ConnectionRepository.class);
		when(connectionRepository.findById(connectionId)).thenReturn(Optional.of(connection));
		ConnectionService service = new ConnectionServiceImpl(
				connectionRepository,
				mock(UserRepository.class),
				Clock.systemUTC(),
				new ContentModerationService(""));

		assertThatThrownBy(() -> service.accept(receiverId, connectionId))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("Somente profissionais");
	}
}
