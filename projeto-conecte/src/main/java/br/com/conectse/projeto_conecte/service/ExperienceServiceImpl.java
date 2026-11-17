package br.com.conectse.projeto_conecte.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.conectse.projeto_conecte.dto.profile.ExperienceRequest;
import br.com.conectse.projeto_conecte.dto.profile.ExperienceResponse;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.model.entity.ExperienceEntity;
import br.com.conectse.projeto_conecte.repository.ExperienceRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;

@Service
public class ExperienceServiceImpl implements ExperienceService {

	private final ExperienceRepository experienceRepository;
	private final UserRepository userRepository;
	private final ContentModerationService moderationService;

	public ExperienceServiceImpl(
			ExperienceRepository experienceRepository,
			UserRepository userRepository,
			ContentModerationService moderationService) {
		this.experienceRepository = experienceRepository;
		this.userRepository = userRepository;
		this.moderationService = moderationService;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ExperienceResponse> list(UUID userId) {
		return experienceRepository.findAllByUser_IdOrderByStartDateDesc(userId).stream()
				.map(this::toResponse)
				.toList();
	}

	@Override
	@Transactional
	public ExperienceResponse create(UUID userId, ExperienceRequest request) {
		moderationService.requireAllowed(request.role());
		moderationService.requireAllowed(request.organization());
		moderationService.requireAllowed(request.description());
		var user = userRepository.findByIdAndDeletedAtIsNull(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Usuário não encontrado."));
		ExperienceEntity experience = new ExperienceEntity(
				user, request.role().trim(), trimToNull(request.organization()),
				request.startDate(), request.endDate(), trimToNull(request.description()));
		return toResponse(experienceRepository.save(experience));
	}

	@Override
	@Transactional
	public ExperienceResponse update(UUID userId, UUID experienceId, ExperienceRequest request) {
		moderationService.requireAllowed(request.role());
		moderationService.requireAllowed(request.organization());
		moderationService.requireAllowed(request.description());
		ExperienceEntity experience = findOwned(userId, experienceId);
		experience.update(request.role().trim(), trimToNull(request.organization()),
				request.startDate(), request.endDate(), trimToNull(request.description()));
		return toResponse(experience);
	}

	@Override
	@Transactional
	public void delete(UUID userId, UUID experienceId) {
		experienceRepository.delete(findOwned(userId, experienceId));
	}

	private ExperienceEntity findOwned(UUID userId, UUID experienceId) {
		return experienceRepository.findByIdAndUser_Id(experienceId, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "EXPERIENCE_NOT_FOUND",
						"Experiência não encontrada."));
	}

	private ExperienceResponse toResponse(ExperienceEntity experience) {
		return new ExperienceResponse(
				experience.getId(), experience.getRole(), experience.getOrganization(),
				experience.getStartDate(), experience.getEndDate(), experience.getDescription());
	}

	private String trimToNull(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
