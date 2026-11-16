package br.edu.uninassau.conectese.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uninassau.conectese.model.entity.ExperienceEntity;

public interface ExperienceRepository extends JpaRepository<ExperienceEntity, UUID> {

	List<ExperienceEntity> findAllByUser_IdOrderByStartDateDesc(UUID userId);

	Optional<ExperienceEntity> findByIdAndUser_Id(UUID id, UUID userId);
}
