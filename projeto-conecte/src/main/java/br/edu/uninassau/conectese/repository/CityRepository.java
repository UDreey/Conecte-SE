package br.edu.uninassau.conectese.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uninassau.conectese.model.entity.CityEntity;

public interface CityRepository extends JpaRepository<CityEntity, Long> {

	List<CityEntity> findByNameContainingIgnoreCaseOrderByName(String name);

	List<CityEntity> findAllByOrderByName();
}
