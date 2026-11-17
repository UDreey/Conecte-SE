package br.edu.uninassau.conectese.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.edu.uninassau.conectese.model.entity.UserEntity;
import br.edu.uninassau.conectese.model.enums.UserRole;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

	Optional<UserEntity> findByEmailIgnoreCase(String email);

	Optional<UserEntity> findByIdAndDeletedAtIsNull(UUID id);

	boolean existsByEmailIgnoreCase(String email);

	@Query("""
			select distinct user from UserEntity user
			join user.profile profile
			where user.id <> :viewerId
			  and user.deletedAt is null
			  and user.onboardingCompleted = true
			  and user.role = :role
			""")
	List<UserEntity> findProfilesForDiscovery(
			@Param("viewerId") UUID viewerId,
			@Param("role") UserRole role);
}
