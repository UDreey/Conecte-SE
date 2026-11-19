package br.com.conectse.projeto_conecte.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.com.conectse.projeto_conecte.model.entity.ConversationEntity;

public interface ConversationRepository extends JpaRepository<ConversationEntity, UUID> {

	Optional<ConversationEntity> findByConnection_Id(UUID connectionId);

	List<ConversationEntity> findAllByParticipants_Id(UUID userId);

	@EntityGraph(attributePaths = {"participants", "participants.profile", "participants.profile.city", "connection"})
	Page<ConversationEntity> findAllByParticipants_IdAndParticipants_DeletedAtIsNull(
			UUID userId, Pageable pageable);
}
