package br.com.conectse.projeto_conecte.model.entity;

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
@Table(name = "cities", uniqueConstraints = @UniqueConstraint(columnNames = {"state_code", "name"}))
public class CityEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String name;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "state_code", nullable = false)
	private StateEntity state;

	protected CityEntity() {
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public StateEntity getState() {
		return state;
	}
}
