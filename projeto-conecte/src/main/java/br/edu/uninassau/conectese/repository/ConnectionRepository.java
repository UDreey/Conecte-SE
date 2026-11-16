package br.edu.uninassau.conectese.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.edu.uninassau.conectese.model.entity.ConnectionEntity;
import br.edu.uninassau.conectese.model.enums.ConnectionStatus;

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
			select count(connection) from ConnectionEntity connection
			where connection.status = br.edu.uninassau.conectese.model.enums.ConnectionStatus.ACEITA
			  and (connection.requester.id = :userId or connection.receiver.id = :userId)
			""")
	long countAcceptedForUser(@Param("userId") UUID userId);

	boolean existsByIdAndStatus(UUID id, ConnectionStatus status);
}
