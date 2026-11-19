package br.com.conectse.projeto_conecte.connection.domain;

import java.time.Instant;
import java.util.UUID;

import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.connection.domain.ConnectionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "connections")
public class ConnectionEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "requester_id", nullable = false)
	private UserEntity requester;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "receiver_id", nullable = false)
	private UserEntity receiver;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 12)
	private ConnectionStatus status;

	@Column(length = 250)
	private String message;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "responded_at")
	private Instant respondedAt;

	@Version
	private long version;

	protected ConnectionEntity() {
	}

	public ConnectionEntity(UserEntity requester, UserEntity receiver, String message, Instant createdAt) {
		this.requester = requester;
		this.receiver = receiver;
		this.message = message;
		this.createdAt = createdAt;
		this.status = ConnectionStatus.PENDENTE;
	}

	public void restart(UserEntity requester, UserEntity receiver, String message, Instant createdAt) {
		this.requester = requester;
		this.receiver = receiver;
		this.message = message;
		this.createdAt = createdAt;
		this.respondedAt = null;
		this.status = ConnectionStatus.PENDENTE;
	}

	public void accept(Instant at) {
		status = ConnectionStatus.ACEITA;
		respondedAt = at;
	}

	public void reject(Instant at) {
		status = ConnectionStatus.RECUSADA;
		respondedAt = at;
	}

	public void cancel(Instant at) {
		status = ConnectionStatus.CANCELADA;
		respondedAt = at;
	}

	public UUID getId() {
		return id;
	}

	public UserEntity getRequester() {
		return requester;
	}

	public UserEntity getReceiver() {
		return receiver;
	}

	public ConnectionStatus getStatus() {
		return status;
	}

	public String getMessage() {
		return message;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
