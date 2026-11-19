package br.com.conectse.projeto_conecte.model.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_profiles")
public class UserProfileEntity {

	@Id
	@Column(name = "user_id")
	private java.util.UUID userId;

	@MapsId
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	private UserEntity user;

	@Column(name = "display_name", nullable = false, length = 80)
	private String displayName;

	@Column(name = "birth_date", nullable = false)
	private LocalDate birthDate;

	@jakarta.persistence.ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "city_id", nullable = false)
	private CityEntity city;

	@Column(length = 120)
	private String headline;

	@Column(length = 300)
	private String bio;

	@Column(name = "photo_path", length = 500)
	private String photoPath;

	@Column(name = "needs_description", length = 400)
	private String needsDescription;

	protected UserProfileEntity() {
	}

	public UserProfileEntity(UserEntity user, String displayName, LocalDate birthDate, CityEntity city, String bio) {
		this.user = user;
		this.displayName = displayName;
		this.birthDate = birthDate;
		this.city = city;
		this.bio = bio;
	}

	public void update(String displayName, LocalDate birthDate, CityEntity city, String bio, String headline) {
		this.displayName = displayName;
		this.birthDate = birthDate;
		this.city = city;
		this.bio = bio;
		this.headline = headline;
	}

	public void updateNeeds(String needsDescription) {
		this.needsDescription = needsDescription;
	}

	public void updatePhotoPath(String photoPath) {
		this.photoPath = photoPath;
	}

	public java.util.UUID getUserId() {
		return userId;
	}

	public String getDisplayName() {
		return displayName;
	}

	public LocalDate getBirthDate() {
		return birthDate;
	}

	public CityEntity getCity() {
		return city;
	}

	public String getHeadline() {
		return headline;
	}

	public String getBio() {
		return bio;
	}

	public String getPhotoPath() {
		return photoPath;
	}

	public String getNeedsDescription() {
		return needsDescription;
	}
}
