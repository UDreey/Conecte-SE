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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "favorites", uniqueConstraints = @UniqueConstraint(
		name = "uq_favorites_owner_target", columnNames = {"owner_user_id", "target_user_id"}))
public class FavoriteEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "owner_user_id", nullable = false)
	private UserEntity owner;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "target_user_id", nullable = false)
	private UserEntity target;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected FavoriteEntity() {
	}

	public FavoriteEntity(UserEntity owner, UserEntity target, Instant createdAt) {
		this.owner = owner;
		this.target = target;
		this.createdAt = createdAt;
	}

	public UUID getId() {
		return id;
	}

	public UserEntity getOwner() {
		return owner;
	}

	public UserEntity getTarget() {
		return target;
	}
}
