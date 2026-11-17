package br.com.conectse.projeto_conecte.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "states")
public class StateEntity {

	@Id
	@Column(name = "code", length = 2)
	private String code;

	@Column(nullable = false, unique = true, length = 100)
	private String name;

	protected StateEntity() {
	}

	public String getCode() {
		return code;
	}

	public String getName() {
		return name;
	}
}
