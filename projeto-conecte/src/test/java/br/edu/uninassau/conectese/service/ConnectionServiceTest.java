package br.edu.uninassau.conectese.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import br.edu.uninassau.conectese.exception.ApiException;
import br.edu.uninassau.conectese.model.entity.ConnectionEntity;
import br.edu.uninassau.conectese.model.entity.UserEntity;
import br.edu.uninassau.conectese.model.enums.ConnectionStatus;
import br.edu.uninassau.conectese.repository.ConnectionRepository;
import br.edu.uninassau.conectese.repository.UserRepository;

class ConnectionServiceTest {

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
}
