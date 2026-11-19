package br.com.conectse.projeto_conecte.model.entity;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import br.com.conectse.projeto_conecte.model.enums.UserRole;

@Entity
@Table(name = "users")
public class UserEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "full_name", nullable = false, length = 160)
	private String fullName;

	@Column(nullable = false, unique = true, length = 254)
	private String email;

	@Column(name = "password_hash", nullable = false, length = 100)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16, updatable = false)
	private UserRole role;

	@Column(name = "onboarding_step", nullable = false)
	private short onboardingStep = 1;

	@Column(name = "onboarding_completed", nullable = false)
	private boolean onboardingCompleted;

	@Column(name = "terms_accepted_at", nullable = false)
	private Instant termsAcceptedAt;

	@Column(name = "terms_version", nullable = false, length = 40)
	private String termsVersion;

	@Column(name = "last_seen_at")
	private Instant lastSeenAt;

	@Column(name = "deleted_at")
	private Instant deletedAt;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@Version
	private long version;

	@OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
	private UserProfileEntity profile;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "user_areas",
			joinColumns = @JoinColumn(name = "user_id"),
			inverseJoinColumns = @JoinColumn(name = "area_id"))
	private Set<AreaEntity> areas = new HashSet<>();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "user_skills",
			joinColumns = @JoinColumn(name = "user_id"),
			inverseJoinColumns = @JoinColumn(name = "skill_id"))
	private Set<SkillEntity> skills = new HashSet<>();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "user_goals",
			joinColumns = @JoinColumn(name = "user_id"),
			inverseJoinColumns = @JoinColumn(name = "goal_id"))
	private Set<GoalEntity> goals = new HashSet<>();

	protected UserEntity() {
	}

	public UserEntity(
			String fullName,
			String email,
			String passwordHash,
			UserRole role,
			Instant termsAcceptedAt,
			String termsVersion) {
		this.fullName = fullName;
		this.email = email.toLowerCase(java.util.Locale.ROOT);
		this.passwordHash = passwordHash;
		this.role = role;
		this.termsAcceptedAt = termsAcceptedAt;
		this.termsVersion = termsVersion;
		this.createdAt = Instant.now();
		this.updatedAt = this.createdAt;
	}

	public void updateAreasAndSkills(Set<AreaEntity> areas, Set<SkillEntity> skills) {
		this.areas = new HashSet<>(areas);
		this.skills = new HashSet<>(skills);
	}

	public void markSeen(Instant instant) {
		this.lastSeenAt = instant;
	}

	public void delete(Instant instant) {
		this.deletedAt = instant;
		this.fullName = "Conta excluída";
		this.email = "deleted+" + id + "@deleted.invalid";
		this.passwordHash = "{deleted}";
	}

	public void updateGoals(Set<GoalEntity> goals) {
		this.goals = new HashSet<>(goals);
	}

	public void advanceOnboarding(short completedStep) {
		this.onboardingStep = (short) Math.max(this.onboardingStep, completedStep);
		this.onboardingCompleted = this.onboardingStep >= 4;
	}

	public UUID getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public String getEmail() {
		return email;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public UserRole getRole() {
		return role;
	}

	public short getOnboardingStep() {
		return onboardingStep;
	}

	public boolean isOnboardingCompleted() {
		return onboardingCompleted;
	}

	public Instant getTermsAcceptedAt() {
		return termsAcceptedAt;
	}

	public String getTermsVersion() {
		return termsVersion;
	}

	public Instant getLastSeenAt() {
		return lastSeenAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getDeletedAt() {
		return deletedAt;
	}

	public UserProfileEntity getProfile() {
		return profile;
	}

	public Set<AreaEntity> getAreas() {
		return Set.copyOf(areas);
	}

	public Set<SkillEntity> getSkills() {
		return Set.copyOf(skills);
	}

	public Set<GoalEntity> getGoals() {
		return Set.copyOf(goals);
	}

	@PreUpdate
	void updateTimestamp() {
		updatedAt = Instant.now();
	}
}
