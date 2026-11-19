package br.com.conectse.projeto_conecte.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.model.enums.UserRole;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

	Optional<UserEntity> findByEmailIgnoreCase(String email);

	Optional<UserEntity> findByIdAndDeletedAtIsNull(UUID id);

	boolean existsByEmailIgnoreCase(String email);

	Optional<UserEntity> findByIdAndRoleAndDeletedAtIsNull(
			UUID id, UserRole role);

	@EntityGraph(attributePaths = {"profile", "profile.city", "profile.city.state", "areas", "skills"})
	@Query("""
			select distinct user from UserEntity user
			join user.profile profile
			where user.id <> :viewerId
			  and user.deletedAt is null
			  and user.onboardingCompleted = true
			  and user.role = :role
			  and (:cityId is null or profile.city.id = :cityId)
			  and (:areaId is null or exists (
			      select 1 from UserEntity areaUser join areaUser.areas area
			      where areaUser = user and area.id = :areaId))
			  and (:skillId is null or exists (
			      select 1 from UserEntity skillUser join skillUser.skills skill
			      where skillUser = user and skill.id = :skillId))
			  and (lower(profile.displayName) like concat('%', lower(:query), '%')
			      or exists (
			      select 1 from UserEntity skillUser join skillUser.skills skill
			      where skillUser = user and lower(skill.name) like concat('%', lower(:query), '%')))
			""")
	Page<UserEntity> findDiscoveryPage(
			@Param("viewerId") UUID viewerId,
			@Param("role") UserRole role,
			@Param("query") String query,
			@Param("areaId") Long areaId,
			@Param("skillId") Long skillId,
			@Param("cityId") Long cityId,
			Pageable pageable);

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
