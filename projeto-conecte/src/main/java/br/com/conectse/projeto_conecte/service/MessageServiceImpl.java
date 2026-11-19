package br.com.conectse.projeto_conecte.service;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.conectse.projeto_conecte.dto.message.ConversationResponse;
import br.com.conectse.projeto_conecte.dto.message.ConversationPageResponse;
import br.com.conectse.projeto_conecte.dto.message.MessagePageResponse;
import br.com.conectse.projeto_conecte.dto.message.MessageResponse;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.connection.domain.ConnectionEntity;
import br.com.conectse.projeto_conecte.model.entity.ConversationEntity;
import br.com.conectse.projeto_conecte.model.entity.MessageEntity;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.connection.domain.ConnectionStatus;
import br.com.conectse.projeto_conecte.connection.repository.ConnectionRepository;
import br.com.conectse.projeto_conecte.repository.ConversationRepository;
import br.com.conectse.projeto_conecte.repository.MessageRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;

@Service
public class MessageServiceImpl implements MessageService {

	private final ConversationRepository conversationRepository;
	private final MessageRepository messageRepository;
	private final ConnectionRepository connectionRepository;
	private final UserRepository userRepository;
	private final ContentModerationService moderationService;
	private final Clock clock;

	public MessageServiceImpl(
			ConversationRepository conversationRepository,
			MessageRepository messageRepository,
			ConnectionRepository connectionRepository,
			UserRepository userRepository,
			ContentModerationService moderationService,
			Clock clock) {
		this.conversationRepository = conversationRepository;
		this.messageRepository = messageRepository;
		this.connectionRepository = connectionRepository;
		this.userRepository = userRepository;
		this.moderationService = moderationService;
		this.clock = clock;
	}

	@Override
	@Transactional
	public ConversationResponse openConversation(UUID userId, UUID targetUserId) {
		if (userId.equals(targetUserId)) {
			throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "SELF_CONVERSATION",
					"Não é possível abrir uma conversa consigo mesmo.");
		}
		UserEntity user = getActiveUser(userId);
		UserEntity target = getActiveUser(targetUserId);
		ConnectionEntity acceptedConnection = requireAcceptedConnection(userId, targetUserId);
		ConversationEntity conversation = conversationRepository.findByConnection_Id(acceptedConnection.getId())
				.orElseGet(() -> conversationRepository.save(
						new ConversationEntity(acceptedConnection, Set.of(user, target), clock.instant())));
		return toConversation(conversation, userId);
	}

	@Override
	@Transactional(readOnly = true)
	public ConversationPageResponse conversations(UUID userId, Boolean unread, String query, int page, int size) {
		validatePage(page, size);
		String normalizedQuery = query == null ? null : query.trim().toLowerCase(java.util.Locale.ROOT);
		var result = conversationRepository.findAllByParticipants_IdAndParticipants_DeletedAtIsNull(
				userId, PageRequest.of(page, size));
		var content = result.getContent().stream()
				.map(conversation -> toConversation(conversation, userId))
				.filter(conversation -> unread == null || !unread || conversation.unreadCount() > 0)
				.filter(conversation -> normalizedQuery == null || normalizedQuery.isBlank()
						|| conversation.displayName().toLowerCase(java.util.Locale.ROOT).contains(normalizedQuery))
				.sorted(Comparator.comparing(
						(ConversationResponse conversation) -> conversation.lastMessageAt() == null
								? java.time.Instant.MIN : conversation.lastMessageAt()).reversed())
				.toList();
		return new ConversationPageResponse(content, result.getTotalElements(), page, size);
	}

	@Override
	@Transactional(readOnly = true)
	public MessagePageResponse messages(UUID userId, UUID conversationId, int page, int size) {
		validatePage(page, size);
		ConversationEntity conversation = requireParticipant(conversationId, userId);
		UserEntity other = otherParticipant(conversation, userId);
		requireAcceptedConnection(userId, other.getId());
		var result = messageRepository.findAllByConversation_IdOrderByCreatedAtDesc(
				conversationId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
		List<MessageResponse> content = result.getContent().stream()
				.map(this::toMessage)
				.sorted(Comparator.comparing(MessageResponse::createdAt))
				.toList();
		return new MessagePageResponse(content, result.getTotalElements(), page, size);
	}

	@Override
	@Transactional
	public MessageResponse send(UUID userId, UUID conversationId, String content) {
		ConversationEntity conversation = requireParticipant(conversationId, userId);
		UserEntity other = otherParticipant(conversation, userId);
		requireAcceptedConnection(userId, other.getId());
		String normalizedContent = content.trim();
		moderationService.requireAllowed(normalizedContent);
		UserEntity sender = getActiveUser(userId);
		return toMessage(messageRepository.save(
				new MessageEntity(conversation, sender, normalizedContent, clock.instant())));
	}

	@Override
	@Transactional
	public void markRead(UUID userId, UUID conversationId) {
		ConversationEntity conversation = requireParticipant(conversationId, userId);
		UserEntity other = otherParticipant(conversation, userId);
		requireAcceptedConnection(userId, other.getId());
		messageRepository.markUnreadAsRead(conversationId, userId, clock.instant());
	}

	@Override
	@Transactional(readOnly = true)
	public long unreadCount(UUID userId) {
		return messageRepository.countUnreadForUser(userId);
	}

	private ConnectionEntity requireAcceptedConnection(UUID firstUserId, UUID secondUserId) {
		return connectionRepository.findPair(firstUserId, secondUserId)
				.filter(connection -> connection.getStatus() == ConnectionStatus.ACEITA)
				.orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "ACCEPTED_CONNECTION_REQUIRED",
						"Mensagens só podem ser trocadas entre pessoas com conexão aceita."));
	}

	private ConversationEntity requireParticipant(UUID conversationId, UUID userId) {
		ConversationEntity conversation = conversationRepository.findById(conversationId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CONVERSATION_NOT_FOUND",
						"Conversa não encontrada."));
		if (conversation.getParticipants().stream().noneMatch(participant -> participant.getId().equals(userId))) {
			throw new ApiException(HttpStatus.FORBIDDEN, "CONVERSATION_ACCESS_FORBIDDEN",
					"Você não participa desta conversa.");
		}
		return conversation;
	}

	private UserEntity otherParticipant(ConversationEntity conversation, UUID userId) {
		return conversation.getParticipants().stream()
				.filter(participant -> !participant.getId().equals(userId))
				.findFirst()
				.orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "INVALID_CONVERSATION",
						"A conversa não possui outro participante."));
	}

	private UserEntity getActiveUser(UUID userId) {
		return userRepository.findByIdAndDeletedAtIsNull(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Usuário não encontrado."));
	}

	private ConversationResponse toConversation(ConversationEntity conversation, UUID userId) {
		UserEntity other = otherParticipant(conversation, userId);
		var profile = other.getProfile();
		MessageEntity lastMessage = messageRepository
				.findFirstByConversation_IdOrderByCreatedAtDesc(conversation.getId()).orElse(null);
		return new ConversationResponse(
				conversation.getId(),
				other.getId(),
				profile.getDisplayName(),
				profile.getPhotoPath(),
				lastMessage == null ? null : lastMessage.getContent(),
				lastMessage == null ? null : lastMessage.getCreatedAt(),
				messageRepository.countByConversation_IdAndReadAtIsNullAndSender_IdNot(
						conversation.getId(), userId));
	}

	private MessageResponse toMessage(MessageEntity message) {
		return new MessageResponse(
				message.getId(), message.getSenderId(), message.getContent(),
				message.getCreatedAt(), message.getReadAt());
	}

	private void validatePage(int page, int size) {
		if (page < 0 || size < 1 || size > 100) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PAGE",
					"Página deve ser positiva e o tamanho deve estar entre 1 e 100.");
		}
	}
}
