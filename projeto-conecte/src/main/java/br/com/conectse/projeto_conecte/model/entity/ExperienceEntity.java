package br.com.conectse.projeto_conecte.model.entity;

import java.time.LocalDate;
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
@Table(name = "experiences")
public class ExperienceEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private UserEntity user;

	@Column(nullable = false, length = 120)
	private String role;

	@Column(length = 120)
	private String organization;

	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(length = 500)
	private String description;

	protected ExperienceEntity() {
	}

	public ExperienceEntity(
			UserEntity user, String role, String organization, LocalDate startDate, LocalDate endDate, String description) {
		this.user = user;
		update(role, organization, startDate, endDate, description);
	}

	public void update(String role, String organization, LocalDate startDate, LocalDate endDate, String description) {
		this.role = role;
		this.organization = organization;
		this.startDate = startDate;
		this.endDate = endDate;
		this.description = description;
	}

	public UUID getId() {
		return id;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public String getRole() {
		return role;
	}

	public String getOrganization() {
		return organization;
	}

	public String getDescription() {
		return description;
	}
}
