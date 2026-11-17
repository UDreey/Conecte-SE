package br.com.conectse.projeto_conecte.model.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "ai_interactions")
public class AiInteractionEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private UserEntity user;

	@Column(nullable = false, length = 60)
	private String feature;

	@Column(nullable = false, length = 20)
	private String status;

	@Column(name = "latency_ms", nullable = false)
	private long latencyMs;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected AiInteractionEntity() {
	}

	public AiInteractionEntity(UserEntity user, String feature, String status, long latencyMs, Instant createdAt) {
		this.user = user;
		this.feature = feature;
		this.status = status;
		this.latencyMs = latencyMs;
		this.createdAt = createdAt;
	}
}
