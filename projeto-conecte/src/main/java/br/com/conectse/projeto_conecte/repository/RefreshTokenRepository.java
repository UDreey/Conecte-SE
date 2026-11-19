package br.com.conectse.projeto_conecte.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import br.com.conectse.projeto_conecte.model.entity.RefreshTokenEntity;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, UUID> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select refreshToken from RefreshTokenEntity refreshToken where refreshToken.tokenHash = :tokenHash")
	Optional<RefreshTokenEntity> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select refreshToken from RefreshTokenEntity refreshToken where refreshToken.user.id = :userId")
	List<RefreshTokenEntity> findAllByUserIdForUpdate(@Param("userId") UUID userId);

	void deleteByExpiresAtBefore(Instant instant);

	void deleteByRevokedAtIsNotNull();
}
