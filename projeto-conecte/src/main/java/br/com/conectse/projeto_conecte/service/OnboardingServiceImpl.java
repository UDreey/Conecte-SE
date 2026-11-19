package br.com.conectse.projeto_conecte.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.conectse.projeto_conecte.dto.profile.MeResponse;
import br.com.conectse.projeto_conecte.dto.profile.NeedsStepRequest;
import br.com.conectse.projeto_conecte.dto.profile.ProfileStepRequest;
import br.com.conectse.projeto_conecte.dto.profile.SkillsStepRequest;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.model.entity.AreaEntity;
import br.com.conectse.projeto_conecte.model.entity.GoalEntity;
import br.com.conectse.projeto_conecte.model.entity.SkillEntity;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.model.entity.UserProfileEntity;
import br.com.conectse.projeto_conecte.model.enums.UserRole;
import br.com.conectse.projeto_conecte.repository.AreaRepository;
import br.com.conectse.projeto_conecte.repository.CityRepository;
import br.com.conectse.projeto_conecte.repository.GoalRepository;
import br.com.conectse.projeto_conecte.repository.SkillRepository;
import br.com.conectse.projeto_conecte.repository.UserProfileRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;

@Service
public class OnboardingServiceImpl implements OnboardingService {

	private final UserRepository userRepository;
	private final UserProfileRepository profileRepository;
	private final CityRepository cityRepository;
	private final AreaRepository areaRepository;
	private final SkillRepository skillRepository;
	private final GoalRepository goalRepository;
	private final Clock clock;
	private final int minimumAge;
	private final ContentModerationService contentModerationService;
	private final java.nio.file.Path uploadDir;

	public OnboardingServiceImpl(
			UserRepository userRepository,
			UserProfileRepository profileRepository,
			CityRepository cityRepository,
			AreaRepository areaRepository,
			SkillRepository skillRepository,
			GoalRepository goalRepository,
			Clock clock,
			ContentModerationService contentModerationService,
			int minimumAge) {
		this(userRepository, profileRepository, cityRepository, areaRepository, skillRepository,
				goalRepository, clock, contentModerationService, minimumAge,
				System.getProperty("java.io.tmpdir") + "/conecte-se/photos");
	}

	@Autowired
	public OnboardingServiceImpl(
			UserRepository userRepository,
			UserProfileRepository profileRepository,
			CityRepository cityRepository,
			AreaRepository areaRepository,
			SkillRepository skillRepository,
			GoalRepository goalRepository,
			Clock clock,
			ContentModerationService contentModerationService,
			@Value("${app.profile.minimum-age:50}") int minimumAge,
			@Value("${app.profile.photo-directory:${java.io.tmpdir}/conecte-se/photos}") String photoDirectory) {
		this.userRepository = userRepository;
		this.profileRepository = profileRepository;
		this.cityRepository = cityRepository;
		this.areaRepository = areaRepository;
		this.skillRepository = skillRepository;
		this.goalRepository = goalRepository;
		this.clock = clock;
		this.contentModerationService = contentModerationService;
		this.minimumAge = minimumAge;
		this.uploadDir = java.nio.file.Path.of(photoDirectory);
	}

	@Override
	@Transactional(readOnly = true)
	public MeResponse getMe(UUID userId) {
		return toResponse(getUser(userId));
	}

	@Override
	@Transactional
	public MeResponse updateProfile(UUID userId, ProfileStepRequest request) {
		LocalDate today = LocalDate.now(clock);
		if (Period.between(request.birthDate(), today).getYears() < minimumAge) {
			throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "MINIMUM_AGE_NOT_MET",
					"É necessário ter pelo menos " + minimumAge + " anos para criar um perfil.");
		}
		UserEntity user = getUser(userId);
		var city = cityRepository.findById(request.cityId())
				.orElseThrow(() -> new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
						"CITY_NOT_FOUND", "A cidade selecionada não foi encontrada."));
		String displayName = request.displayName().trim();
		String bio = trimToNull(request.bio());
		String headline = trimToNull(request.headline());
		contentModerationService.requireAllowed(displayName);
		contentModerationService.requireAllowed(headline);
		contentModerationService.requireAllowed(bio);
		UserProfileEntity profile = profileRepository.findByUserId(userId)
				.orElseGet(() -> new UserProfileEntity(user, displayName, request.birthDate(), city, bio));
		profile.update(displayName, request.birthDate(), city, bio, headline);
		profileRepository.save(profile);
		user.advanceOnboarding((short) 2);
		return toResponse(user);
	}

	@Override
	@Transactional
	public MeResponse updateSkills(UUID userId, SkillsStepRequest request) {
		UserEntity user = getUser(userId);
		requireRole(user, UserRole.PROFISSIONAL, "Somente profissionais podem cadastrar habilidades oferecidas.");
		if (user.getOnboardingStep() < 2 || profileRepository.findByUserId(userId).isEmpty()) {
			throw new ApiException(HttpStatus.CONFLICT, "ONBOARDING_STEP_REQUIRED",
					"Conclua primeiro a etapa do perfil.");
		}

		Set<AreaEntity> areas = findAreas(request.areaIds());
		Set<SkillEntity> skills = findPredefinedSkills(request.skillIds());
		Set<String> selectedNames = skills.stream()
				.map(SkillEntity::getNormalizedName)
				.collect(Collectors.toCollection(HashSet::new));
		if (request.customSkills() != null) {
			for (String value : request.customSkills()) {
				String name = value.trim();
				if (name.isEmpty()) {
					continue;
				}
					contentModerationService.requireAllowed(name);
				String normalizedName = name.toLowerCase(Locale.ROOT);
				if (selectedNames.add(normalizedName)) {
					SkillEntity skill = skillRepository.findByNormalizedName(normalizedName)
							.orElseGet(() -> skillRepository.save(new SkillEntity(name, normalizedName, false)));
					skills.add(skill);
				}
			}
		}
		user.updateAreasAndSkills(areas, skills);
		user.advanceOnboarding((short) 4);
		return toResponse(userRepository.save(user));
	}

	@Override
	@Transactional
	public MeResponse updateNeeds(UUID userId, NeedsStepRequest request) {
		UserEntity user = getUser(userId);
		requireRole(user, UserRole.CLIENTE, "Somente clientes podem cadastrar objetivos de aprendizagem.");
		if (user.getOnboardingStep() < 2 || profileRepository.findByUserId(userId).isEmpty()) {
			throw new ApiException(HttpStatus.CONFLICT, "ONBOARDING_STEP_REQUIRED",
					"Conclua primeiro a etapa do perfil.");
		}
		Set<GoalEntity> goals = findGoals(request.goalIds());
		UserProfileEntity profile = profileRepository.findByUserId(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "PROFILE_REQUIRED",
						"Conclua primeiro a etapa do perfil."));
		contentModerationService.requireAllowed(request.needsDescription());
		profile.updateNeeds(trimToNull(request.needsDescription()));
		user.updateGoals(goals);
		user.advanceOnboarding((short) 4);
		userRepository.save(user);
		return toResponse(user);
	}

	@Override
	@Transactional
	public void deleteAccount(UUID userId) {
		UserEntity user = getUser(userId);
		user.delete(clock.instant());
		userRepository.saveAndFlush(user);
	}

	@Override
	@Transactional
	public MeResponse uploadPhoto(UUID userId, byte[] content, String originalFilename) {
		if (content.length > 5 * 1024 * 1024) {
			throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "PHOTO_TOO_LARGE",
					"A foto deve ter no máximo 5 MB.");
		}
		UserEntity user = getUser(userId);
		UserProfileEntity profile = profileRepository.findByUserId(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "PROFILE_REQUIRED",
						"Conclua primeiro a etapa do perfil."));
		try {
			java.nio.file.Files.createDirectories(uploadDir);
			String extension = "";
			if (originalFilename != null) {
				int dot = originalFilename.lastIndexOf('.');
				if (dot >= 0) {
					String candidate = originalFilename.substring(dot).toLowerCase(java.util.Locale.ROOT);
					if (candidate.matches("\\.(jpg|jpeg|png|webp)")) {
						extension = candidate;
					}
				}
			}
			if (extension.isEmpty()) {
				throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "INVALID_PHOTO",
						"Envie uma imagem JPG, PNG ou WebP.");
			}
			String fileName = userId + "-" + java.util.UUID.randomUUID() + extension;
			java.nio.file.Files.write(uploadDir.resolve(fileName), content);
			profile.updatePhotoPath(fileName);
			profileRepository.save(profile);
			return toResponse(user);
		} catch (java.io.IOException exception) {
			throw new IllegalStateException("Não foi possível armazenar a foto.", exception);
		}
	}

	private Set<AreaEntity> findAreas(java.util.List<Long> ids) {
		Set<Long> distinctIds = new HashSet<>(ids);
		Set<AreaEntity> result = new HashSet<>(areaRepository.findAllById(distinctIds));
		if (result.size() != distinctIds.size()) {
			throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "AREA_NOT_FOUND",
					"Uma ou mais áreas selecionadas não foram encontradas.");
		}
		return result;
	}

	private Set<SkillEntity> findPredefinedSkills(java.util.List<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return new HashSet<>();
		}
		Set<Long> distinctIds = new HashSet<>(ids);
		Set<SkillEntity> result = new HashSet<>(skillRepository.findAllById(distinctIds));
		if (result.size() != distinctIds.size()) {
			throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "SKILL_NOT_FOUND",
					"Uma ou mais habilidades selecionadas não foram encontradas.");
		}
		return result;
	}

	private Set<GoalEntity> findGoals(java.util.List<Long> ids) {
		Set<Long> distinctIds = new HashSet<>(ids);
		Set<GoalEntity> result = new HashSet<>(goalRepository.findAllById(distinctIds));
		if (result.size() != distinctIds.size()) {
			throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "GOAL_NOT_FOUND",
					"Um ou mais objetivos selecionados não foram encontrados.");
		}
		return result;
	}

	private UserEntity getUser(UUID userId) {
		return userRepository.findByIdAndDeletedAtIsNull(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND",
						"Usuário não encontrado."));
	}

	private MeResponse toResponse(UserEntity user) {
		var profileData = profileRepository.findByUserId(user.getId())
				.map(profile -> new MeResponse.Profile(
						profile.getDisplayName(),
						profile.getBirthDate(),
						profile.getCity().getId(),
						profile.getCity().getName(),
						profile.getCity().getState().getCode(),
						profile.getHeadline(),
						profile.getBio(),
						profile.getPhotoPath(),
						profile.getNeedsDescription()))
				.orElse(null);
		return new MeResponse(
				user.getId(),
				user.getFullName(),
				user.getEmail(),
				user.getRole(),
				user.getOnboardingStep(),
				user.isOnboardingCompleted(),
				user.getTermsVersion(),
				profileData,
				user.getAreas().stream().map(AreaEntity::getName).sorted().toList(),
				user.getSkills().stream().map(SkillEntity::getName).sorted().toList(),
				user.getGoals().stream().map(GoalEntity::getName).sorted().toList());
	}

	private void requireRole(UserEntity user, UserRole role, String message) {
		if (user.getRole() != role) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ROLE_ACTION_FORBIDDEN", message);
		}
	}

	private String trimToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
