package br.com.conectse.projeto_conecte.recommendation.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.conectse.projeto_conecte.recommendation.dto.CompatibilityResult;
import br.com.conectse.projeto_conecte.recommendation.dto.UserCardResponse;
import br.com.conectse.projeto_conecte.recommendation.dto.UserPageResponse;
import br.com.conectse.projeto_conecte.recommendation.dto.PublicProfileResponse;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.model.enums.UserRole;
import br.com.conectse.projeto_conecte.connection.repository.ConnectionRepository;
import br.com.conectse.projeto_conecte.repository.ExperienceRepository;
import br.com.conectse.projeto_conecte.repository.FavoriteRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;

@Service
public class DiscoveryServiceImpl implements DiscoveryService {

	private final UserRepository userRepository;
	private final FavoriteRepository favoriteRepository;
	private final ConnectionRepository connectionRepository;
	private final ExperienceRepository experienceRepository;
	private final CompatibilityCalculator compatibilityCalculator;
	private final Clock clock;

	public DiscoveryServiceImpl(
			UserRepository userRepository,
			FavoriteRepository favoriteRepository,
			ConnectionRepository connectionRepository,
			ExperienceRepository experienceRepository,
			CompatibilityCalculator compatibilityCalculator,
			Clock clock) {
		this.userRepository = userRepository;
		this.favoriteRepository = favoriteRepository;
		this.connectionRepository = connectionRepository;
		this.experienceRepository = experienceRepository;
		this.compatibilityCalculator = compatibilityCalculator;
		this.clock = clock;
	}

	@Override
	@Transactional(readOnly = true)
	public UserPageResponse recommendations(
			UUID viewerId, Long areaId, Long skillId, Long cityId, Integer minCompatibility, int page, int size) {
		return page(viewerId, null, areaId, skillId, cityId, "compatibility", minCompatibility, page, size);
	}

	@Override
	@Transactional(readOnly = true)
	public UserPageResponse search(
			UUID viewerId, String query, Long areaId, Long skillId, Long cityId, String sort, int page, int size) {
		return page(viewerId, normalizeQuery(query), areaId, skillId, cityId,
				sort == null ? "recent" : sort, null, page, size);
	}

	@Override
	@Transactional(readOnly = true)
	public UserCardResponse card(UUID viewerId, UUID targetId) {
		if (viewerId.equals(targetId)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Perfil não encontrado.");
		}
		UserEntity viewer = getUser(viewerId);
		requireRole(viewer, UserRole.CLIENTE, "Somente clientes podem descobrir profissionais.");
		UserEntity target = getDiscoverableUser(viewerId, targetId);
		return toCard(viewer, target, favoriteRepository.existsByOwner_IdAndTarget_Id(viewerId, targetId));
	}

	@Override
	@Transactional(readOnly = true)
	public PublicProfileResponse publicProfile(UUID viewerId, UUID targetId) {
		if (viewerId.equals(targetId)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Perfil não encontrado.");
		}
		UserEntity viewer = getUser(viewerId);
		requireRole(viewer, UserRole.CLIENTE, "Somente clientes podem descobrir profissionais.");
		UserEntity target = getDiscoverableUser(viewerId, targetId);
		var profile = target.getProfile();
		CompatibilityResult compatibility = compatibilityCalculator.calculate(viewer, target);
		String connectionStatus = connectionRepository.findPair(viewerId, targetId)
				.map(connection -> switch (connection.getStatus()) {
					case PENDENTE -> connection.getRequester().getId().equals(viewerId)
							? "PENDING_SENT" : "PENDING_RECEIVED";
					case ACEITA -> "ACCEPTED";
					case RECUSADA, CANCELADA -> "NONE";
				})
				.orElse("NONE");
		Instant seen = target.getLastSeenAt();
		boolean online = seen != null && seen.isAfter(clock.instant().minusSeconds(300));
		return new PublicProfileResponse(
				target.getId(),
				target.getRole(),
				profile.getDisplayName(),
				profile.getHeadline(),
				profile.getCity().getName(),
				profile.getCity().getState().getCode(),
				profile.getPhotoPath(),
				profile.getBio(),
				online,
				compatibility.score(),
				connectionStatus,
				connectionRepository.countAcceptedForUser(targetId),
				experienceYears(targetId),
				target.getAreas().stream().map(area -> area.getName()).sorted().toList(),
				target.getSkills().stream().map(skill -> skill.getName()).sorted().toList(),
				compatibility.reasons());
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserCardResponse> favorites(UUID viewerId) {
		UserEntity viewer = getUser(viewerId);
		requireRole(viewer, UserRole.CLIENTE, "Somente clientes podem consultar profissionais favoritos.");
		Set<UUID> favoriteIds = favoriteRepository.findTargetIdsByOwnerId(viewerId);
		return userRepository.findProfilesForDiscovery(viewerId, UserRole.PROFISSIONAL).stream()
				.filter(user -> favoriteIds.contains(user.getId()))
				.filter(user -> user.getDeletedAt() == null && user.isOnboardingCompleted())
				.map(user -> toCard(viewer, user, true))
				.sorted(Comparator.comparingInt(UserCardResponse::compatibility).reversed())
				.toList();
	}

	private UserPageResponse page(
			UUID viewerId,
			String query,
			Long areaId,
			Long skillId,
			Long cityId,
			String sort,
			Integer minCompatibility,
			int page,
			int size) {
		if (page < 0 || size < 1 || size > 100) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PAGE",
					"Página deve ser positiva e o tamanho deve estar entre 1 e 100.");
		}
		if (minCompatibility != null && (minCompatibility < 0 || minCompatibility > 100)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_COMPATIBILITY",
					"A compatibilidade mínima deve estar entre 0 e 100.");
		}
		UserEntity viewer = getUser(viewerId);
		requireRole(viewer, UserRole.CLIENTE, "Somente clientes podem descobrir profissionais.");
		Set<UUID> favoriteIds = favoriteRepository.findTargetIdsByOwnerId(viewerId);
		Sort sortOrder = "recent".equals(sort)
				? Sort.by(Sort.Direction.DESC, "createdAt")
				: Sort.unsorted();
		var result = userRepository.findDiscoveryPage(
				viewerId, UserRole.PROFISSIONAL, query == null ? "" : query, areaId, skillId, cityId,
				PageRequest.of(page, size, sortOrder));
		List<ScoredCard> matches = result.getContent().stream()
				.map(user -> new ScoredCard(
						toCard(viewer, user, favoriteIds.contains(user.getId())), user.getCreatedAt()))
				.filter(candidate -> minCompatibility == null
						|| candidate.card().compatibility() >= minCompatibility)
				.sorted("compatibility".equals(sort) ? order(sort) : Comparator.comparing(ScoredCard::createdAt).reversed())
				.toList();
		return new UserPageResponse(
				matches.stream().map(ScoredCard::card).toList(),
				result.getTotalElements(), page, size, clock.instant());
	}

	private Comparator<ScoredCard> order(String sort) {
		return switch (sort) {
			case "compatibility" -> Comparator.comparingInt(
					(ScoredCard candidate) -> candidate.card().compatibility()).reversed()
					.thenComparing(candidate -> candidate.card().displayName());
			case "recent" -> Comparator.comparing(ScoredCard::createdAt).reversed();
			default -> throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SORT",
					"Ordenação deve ser 'compatibility' ou 'recent'.");
		};
	}

	private boolean matches(UserEntity user, String query, Long areaId, Long skillId, Long cityId) {
		if (cityId != null && !cityId.equals(user.getProfile().getCity().getId())) {
			return false;
		}
		if (areaId != null && user.getAreas().stream().noneMatch(area -> area.getId().equals(areaId))) {
			return false;
		}
		if (skillId != null && user.getSkills().stream().noneMatch(skill -> skill.getId().equals(skillId))) {
			return false;
		}
		if (query == null) {
			return true;
		}
		String search = query.toLowerCase(java.util.Locale.ROOT);
		return user.getProfile().getDisplayName().toLowerCase(java.util.Locale.ROOT).contains(search)
				|| user.getSkills().stream().anyMatch(skill ->
						skill.getName().toLowerCase(java.util.Locale.ROOT).contains(search));
	}

	private UserCardResponse toCard(UserEntity viewer, UserEntity target, boolean favorited) {
		CompatibilityResult compatibility = compatibilityCalculator.calculate(viewer, target);
		var profile = target.getProfile();
		return new UserCardResponse(
				target.getId(),
				target.getRole(),
				profile.getDisplayName(),
				profile.getHeadline(),
				profile.getCity().getName(),
				profile.getPhotoPath(),
				target.getSkills().stream().map(skill -> skill.getName()).sorted().limit(3).toList(),
				miniBio(profile.getBio()),
				compatibility.score(),
				favorited);
	}

	private UserEntity getUser(UUID userId) {
		return userRepository.findByIdAndDeletedAtIsNull(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Usuário não encontrado."));
	}

	private UserEntity getDiscoverableUser(UUID viewerId, UUID targetId) {
		return userRepository.findByIdAndRoleAndDeletedAtIsNull(targetId, UserRole.PROFISSIONAL)
				.filter(user -> user.isOnboardingCompleted())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Perfil não encontrado."));
	}

	private void requireRole(UserEntity user, UserRole role, String message) {
		if (user.getRole() != role) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ROLE_ACTION_FORBIDDEN", message);
		}
	}

	private String normalizeQuery(String query) {
		return query == null || query.isBlank() ? null : query.trim();
	}

	private String miniBio(String bio) {
		if (bio == null || bio.length() <= 160) {
			return bio;
		}
		return bio.substring(0, 157) + "...";
	}

	private int experienceYears(UUID userId) {
		List<ExperiencePeriod> periods = experienceRepository.findAllByUser_IdOrderByStartDateDesc(userId).stream()
				.map(experience -> new ExperiencePeriod(
						experience.getStartDate(),
						experience.getEndDate() == null ? LocalDate.now(clock) : experience.getEndDate()))
				.sorted(Comparator.comparing(ExperiencePeriod::start))
				.toList();
		if (periods.isEmpty()) {
			return 0;
		}
		List<ExperiencePeriod> merged = new ArrayList<>();
		for (ExperiencePeriod period : periods) {
			if (merged.isEmpty()) {
				merged.add(period);
				continue;
			}
			ExperiencePeriod last = merged.get(merged.size() - 1);
			if (!period.start().isAfter(last.end().plusDays(1))) {
				merged.set(merged.size() - 1,
						new ExperiencePeriod(last.start(), period.end().isAfter(last.end()) ? period.end() : last.end()));
			} else {
				merged.add(period);
			}
		}
		long days = merged.stream()
				.mapToLong(period -> java.time.temporal.ChronoUnit.DAYS.between(period.start(), period.end()))
				.sum();
		return (int) (days / 365.2425);
	}

	private record ExperiencePeriod(LocalDate start, LocalDate end) {
	}

	private record ScoredCard(UserCardResponse card, Instant createdAt) {
	}
}
