package br.edu.uninassau.conectese.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uninassau.conectese.model.entity.AiInteractionEntity;

public interface AiInteractionRepository extends JpaRepository<AiInteractionEntity, UUID> {
}
