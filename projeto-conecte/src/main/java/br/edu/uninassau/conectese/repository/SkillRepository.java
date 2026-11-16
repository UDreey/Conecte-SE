package br.edu.uninassau.conectese.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uninassau.conectese.model.entity.SkillEntity;

public interface SkillRepository extends JpaRepository<SkillEntity, Long> {

	Optional<SkillEntity> findByNormalizedName(String normalizedName);

	List<SkillEntity> findAllByOrderByName();

	List<SkillEntity> findAllByNameContainingIgnoreCaseOrderByName(String name);
}
