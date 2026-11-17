package br.com.conectse.projeto_conecte.recommendation.service;

import br.com.conectse.projeto_conecte.recommendation.dto.CompatibilityResult;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;

public interface CompatibilityCalculator {

	CompatibilityResult calculate(UserEntity first, UserEntity second);
}
