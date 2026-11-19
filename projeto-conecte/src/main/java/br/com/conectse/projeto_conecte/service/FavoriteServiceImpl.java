package br.com.conectse.projeto_conecte.service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.model.entity.FavoriteEntity;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.model.enums.UserRole;
import br.com.conectse.projeto_conecte.repository.FavoriteRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;
import br.com.conectse.projeto_conecte.recommendation.service.DiscoveryService;

@Service
public class FavoriteServiceImpl implements FavoriteService {

	private final FavoriteRepository favoriteRepository;
	private final UserRepository userRepository;
	private final DiscoveryService discoveryService;
	private final Clock clock;

	public FavoriteServiceImpl(
			FavoriteRepository favoriteRepository,
			UserRepository userRepository,
			DiscoveryService discoveryService,
			Clock clock) {
		this.favoriteRepository = favoriteRepository;
		this.userRepository = userRepository;
		this.discoveryService = discoveryService;
		this.clock = clock;
	}

	@Override
	@Transactional
	public void add(UUID ownerId, UUID targetId) {
		if (ownerId.equals(targetId)) {
			throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "SELF_FAVORITE",
					"Não é possível favoritar o próprio perfil.");
		}
		var owner = getClient(ownerId);
		var target = userRepository.findByIdAndRoleAndDeletedAtIsNull(targetId, UserRole.PROFISSIONAL)
				.filter(UserEntity::isOnboardingCompleted)
				.or(() -> userRepository.findProfilesForDiscovery(ownerId, UserRole.PROFISSIONAL).stream()
						.filter(user -> user.getId().equals(targetId))
						.findFirst())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Perfil não encontrado."));
		if (!favoriteRepository.existsByOwner_IdAndTarget_Id(ownerId, targetId)) {
			favoriteRepository.save(new FavoriteEntity(owner, target, clock.instant()));
		}
	}

	@Override
	@Transactional
	public void remove(UUID ownerId, UUID targetId) {
		getClient(ownerId);
		favoriteRepository.deleteByOwner_IdAndTarget_Id(ownerId, targetId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<br.com.conectse.projeto_conecte.recommendation.dto.UserCardResponse> list(UUID ownerId) {
		return discoveryService.favorites(ownerId);
	}

	private UserEntity getClient(UUID ownerId) {
		UserEntity owner = userRepository.findByIdAndDeletedAtIsNull(ownerId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Usuário não encontrado."));
		if (owner.getRole() != UserRole.CLIENTE) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ROLE_ACTION_FORBIDDEN",
					"Somente clientes podem favoritar profissionais.");
		}
		return owner;
	}
}
