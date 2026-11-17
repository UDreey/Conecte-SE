package br.com.conectse.projeto_conecte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.conectse.projeto_conecte.model.entity.AreaEntity;

public interface AreaRepository extends JpaRepository<AreaEntity, Long> {

	java.util.List<AreaEntity> findAllByOrderByName();
}
