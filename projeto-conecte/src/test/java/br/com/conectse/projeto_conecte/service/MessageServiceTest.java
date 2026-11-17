package br.com.conectse.projeto_conecte.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.model.entity.ConversationEntity;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.connection.repository.ConnectionRepository;
import br.com.conectse.projeto_conecte.repository.ConversationRepository;
import br.com.conectse.projeto_conecte.repository.MessageRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;

class MessageServiceTest {

	@Test
	void refusesToSendWhenThereIsNoAcceptedConnection() {
		UUID senderId = UUID.randomUUID();
		UUID receiverId = UUID.randomUUID();
		UUID conversationId = UUID.randomUUID();
		UserEntity sender = mock(UserEntity.class);
		UserEntity receiver = mock(UserEntity.class);
		ConversationEntity conversation = mock(ConversationEntity.class);
		when(sender.getId()).thenReturn(senderId);
		when(receiver.getId()).thenReturn(receiverId);
		when(conversation.getParticipants()).thenReturn(Set.of(sender, receiver));
		ConversationRepository conversationRepository = mock(ConversationRepository.class);
		when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));
		ConnectionRepository connectionRepository = mock(ConnectionRepository.class);
		when(connectionRepository.findPair(senderId, receiverId)).thenReturn(Optional.empty());
		MessageService service = new MessageServiceImpl(
				conversationRepository,
				mock(MessageRepository.class),
				connectionRepository,
				mock(UserRepository.class),
				new ContentModerationService(""),
				Clock.fixed(Instant.parse("2026-11-16T12:00:00Z"), ZoneOffset.UTC));

		assertThatThrownBy(() -> service.send(senderId, conversationId, "Olá!"))
				.isInstanceOf(ApiException.class)
				.satisfies(exception ->
						org.assertj.core.api.Assertions.assertThat(((ApiException) exception).getStatus())
								.isEqualTo(HttpStatus.FORBIDDEN))
				.hasMessageContaining("conexão aceita");
	}
}
