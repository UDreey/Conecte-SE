package br.com.conectse.projeto_conecte.service;

import java.util.List;
import java.util.UUID;

import br.com.conectse.projeto_conecte.dto.profile.ExperienceRequest;
import br.com.conectse.projeto_conecte.dto.profile.ExperienceResponse;

public interface ExperienceService {

	List<ExperienceResponse> list(UUID userId);

	ExperienceResponse create(UUID userId, ExperienceRequest request);

	ExperienceResponse update(UUID userId, UUID experienceId, ExperienceRequest request);

	void delete(UUID userId, UUID experienceId);
}
