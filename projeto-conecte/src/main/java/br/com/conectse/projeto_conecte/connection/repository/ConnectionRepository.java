package br.com.conectse.projeto_conecte.connection.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import br.com.conectse.projeto_conecte.connection.domain.ConnectionEntity;
import br.com.conectse.projeto_conecte.connection.domain.ConnectionStatus;

public interface ConnectionRepository extends JpaRepository<ConnectionEntity, UUID> {

	@Query("""
			select connection from ConnectionEntity connection
			where (connection.requester.id = :firstId and connection.receiver.id = :secondId)
			   or (connection.requester.id = :secondId and connection.receiver.id = :firstId)
			""")
	Optional<ConnectionEntity> findPair(@Param("firstId") UUID firstId, @Param("secondId") UUID secondId);

	@Query("""
			select connection from ConnectionEntity connection
			where connection.status = :status
			  and (connection.requester.id = :userId or connection.receiver.id = :userId)
			order by connection.createdAt desc
			""")
	List<ConnectionEntity> findForUser(
			@Param("userId") UUID userId, @Param("status") ConnectionStatus status);

	@Query("""
			select connection from ConnectionEntity connection
			where connection.status = :status
			  and connection.requester.deletedAt is null
			  and connection.receiver.deletedAt is null
			  and (connection.requester.id = :userId or connection.receiver.id = :userId)
			""")
	Page<ConnectionEntity> findForUserPage(
			@Param("userId") UUID userId,
			@Param("status") ConnectionStatus status,
			Pageable pageable);

	@Query("""
			select count(connection) from ConnectionEntity connection
			where connection.status = br.com.conectse.projeto_conecte.connection.domain.ConnectionStatus.ACEITA
			  and (connection.requester.id = :userId or connection.receiver.id = :userId)
			""")
	long countAcceptedForUser(@Param("userId") UUID userId);

	boolean existsByIdAndStatus(UUID id, ConnectionStatus status);
}
