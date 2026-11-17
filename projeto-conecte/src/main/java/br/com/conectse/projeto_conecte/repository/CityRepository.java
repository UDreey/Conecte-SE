package br.com.conectse.projeto_conecte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.conectse.projeto_conecte.model.entity.CityEntity;

public interface CityRepository extends JpaRepository<CityEntity, Long> {

	List<CityEntity> findByNameContainingIgnoreCaseOrderByName(String name);

	List<CityEntity> findAllByOrderByName();
}
