package br.com.conectse.projeto_conecte.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.com.conectse.projeto_conecte.model.entity.MessageEntity;

public interface MessageRepository extends JpaRepository<MessageEntity, UUID> {

	Page<MessageEntity> findAllByConversation_IdOrderByCreatedAtDesc(UUID conversationId, Pageable pageable);

	java.util.Optional<MessageEntity> findFirstByConversation_IdOrderByCreatedAtDesc(UUID conversationId);

	long countByConversation_IdAndReadAtIsNullAndSender_IdNot(UUID conversationId, UUID userId);

	@Query("""
			select count(message) from MessageEntity message
			join message.conversation conversation
			join conversation.participants participant
			where participant.id = :userId
			  and message.sender.id <> :userId
			  and message.readAt is null
			""")
	long countUnreadForUser(@Param("userId") UUID userId);

	@Modifying
	@Query("""
			update MessageEntity message
			set message.readAt = :readAt
			where message.conversation.id = :conversationId
			  and message.sender.id <> :userId
			  and message.readAt is null
			""")
	int markUnreadAsRead(
			@Param("conversationId") UUID conversationId,
			@Param("userId") UUID userId,
			@Param("readAt") Instant readAt);
}
