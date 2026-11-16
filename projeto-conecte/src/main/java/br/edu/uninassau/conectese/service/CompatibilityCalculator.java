package br.edu.uninassau.conectese.service;

import br.edu.uninassau.conectese.dto.recommendation.CompatibilityResult;
import br.edu.uninassau.conectese.model.entity.UserEntity;

public interface CompatibilityCalculator {

	CompatibilityResult calculate(UserEntity first, UserEntity second);
}
