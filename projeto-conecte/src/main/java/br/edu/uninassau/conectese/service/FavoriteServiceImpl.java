package br.edu.uninassau.conectese.service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.edu.uninassau.conectese.exception.ApiException;
import br.edu.uninassau.conectese.model.entity.FavoriteEntity;
import br.edu.uninassau.conectese.model.entity.UserEntity;
import br.edu.uninassau.conectese.model.enums.UserRole;
import br.edu.uninassau.conectese.repository.FavoriteRepository;
import br.edu.uninassau.conectese.repository.UserRepository;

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
		var target = userRepository.findProfilesForDiscovery(ownerId, UserRole.PROFISSIONAL).stream()
				.filter(user -> user.getId().equals(targetId))
				.findFirst()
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
	public List<br.edu.uninassau.conectese.dto.recommendation.UserCardResponse> list(UUID ownerId) {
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
