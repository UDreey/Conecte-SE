package br.com.conectse.projeto_conecte.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.conectse.projeto_conecte.model.entity.AiInteractionEntity;

public interface AiInteractionRepository extends JpaRepository<AiInteractionEntity, UUID> {
}
