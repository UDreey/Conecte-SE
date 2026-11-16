package br.edu.uninassau.conectese.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uninassau.conectese.model.entity.GoalEntity;

public interface GoalRepository extends JpaRepository<GoalEntity, Long> {

	java.util.List<GoalEntity> findAllByOrderByName();
}
