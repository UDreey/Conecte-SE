package br.edu.uninassau.conectese.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uninassau.conectese.model.entity.AreaEntity;

public interface AreaRepository extends JpaRepository<AreaEntity, Long> {

	java.util.List<AreaEntity> findAllByOrderByName();
}
