package br.com.conectse.projeto_conecte.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.conectse.projeto_conecte.model.entity.UserProfileEntity;

public interface UserProfileRepository extends JpaRepository<UserProfileEntity, UUID> {

	Optional<UserProfileEntity> findByUserId(UUID userId);
}
