package br.com.conectse.projeto_conecte.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.conectse.projeto_conecte.model.entity.ExperienceEntity;

public interface ExperienceRepository extends JpaRepository<ExperienceEntity, UUID> {

	List<ExperienceEntity> findAllByUser_IdOrderByStartDateDesc(UUID userId);

	Optional<ExperienceEntity> findByIdAndUser_Id(UUID id, UUID userId);
}
