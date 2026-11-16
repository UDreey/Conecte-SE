package br.edu.uninassau.conectese.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uninassau.conectese.model.entity.ConversationEntity;

public interface ConversationRepository extends JpaRepository<ConversationEntity, UUID> {

	Optional<ConversationEntity> findByConnection_Id(UUID connectionId);

	List<ConversationEntity> findAllByParticipants_Id(UUID userId);
}
