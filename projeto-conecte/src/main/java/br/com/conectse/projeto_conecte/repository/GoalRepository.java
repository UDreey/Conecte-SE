package br.com.conectse.projeto_conecte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.conectse.projeto_conecte.model.entity.GoalEntity;

public interface GoalRepository extends JpaRepository<GoalEntity, Long> {

	java.util.List<GoalEntity> findAllByOrderByName();
}
