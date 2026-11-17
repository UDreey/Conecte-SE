package br.com.conectse.projeto_conecte.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.com.conectse.projeto_conecte.model.entity.FavoriteEntity;

public interface FavoriteRepository extends JpaRepository<FavoriteEntity, UUID> {

	boolean existsByOwner_IdAndTarget_Id(UUID ownerId, UUID targetId);

	void deleteByOwner_IdAndTarget_Id(UUID ownerId, UUID targetId);

	List<FavoriteEntity> findAllByOwner_IdOrderByCreatedAtDesc(UUID ownerId);

	@Query("select favorite.target.id from FavoriteEntity favorite where favorite.owner.id = :ownerId")
	java.util.Set<UUID> findTargetIdsByOwnerId(@Param("ownerId") UUID ownerId);
}
