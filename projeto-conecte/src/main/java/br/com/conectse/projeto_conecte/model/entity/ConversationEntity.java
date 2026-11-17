package br.com.conectse.projeto_conecte.model.entity;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import br.com.conectse.projeto_conecte.connection.domain.ConnectionEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "conversations")
public class ConversationEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "connection_id", nullable = false, unique = true)
	private ConnectionEntity connection;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "conversation_participants",
			joinColumns = @JoinColumn(name = "conversation_id"),
			inverseJoinColumns = @JoinColumn(name = "user_id"))
	private Set<UserEntity> participants = new HashSet<>();

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected ConversationEntity() {
	}

	public ConversationEntity(ConnectionEntity connection, Set<UserEntity> participants, Instant createdAt) {
		this.connection = connection;
		this.participants = new HashSet<>(participants);
		this.createdAt = createdAt;
	}

	public UUID getId() {
		return id;
	}

	public Set<UserEntity> getParticipants() {
		return Set.copyOf(participants);
	}

	public UUID getConnectionId() {
		return connection.getId();
	}
}
