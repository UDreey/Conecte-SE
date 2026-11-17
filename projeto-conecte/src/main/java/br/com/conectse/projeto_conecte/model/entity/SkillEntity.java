package br.com.conectse.projeto_conecte.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "skills")
public class SkillEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(name = "normalized_name", nullable = false, unique = true, length = 100)
	private String normalizedName;

	@Column(nullable = false)
	private boolean predefined;

	protected SkillEntity() {
	}

	public SkillEntity(String name, String normalizedName, boolean predefined) {
		this.name = name;
		this.normalizedName = normalizedName;
		this.predefined = predefined;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getNormalizedName() {
		return normalizedName;
	}

	public boolean isPredefined() {
		return predefined;
	}
}
