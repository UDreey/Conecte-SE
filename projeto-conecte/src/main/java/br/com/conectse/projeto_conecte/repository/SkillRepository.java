package br.com.conectse.projeto_conecte.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.conectse.projeto_conecte.model.entity.SkillEntity;

public interface SkillRepository extends JpaRepository<SkillEntity, Long> {

	Optional<SkillEntity> findByNormalizedName(String normalizedName);

	List<SkillEntity> findAllByOrderByName();

	List<SkillEntity> findAllByNameContainingIgnoreCaseOrderByName(String name);
}
