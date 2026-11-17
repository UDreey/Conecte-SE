package br.com.conectse.projeto_conecte.recommendation.service;

import java.util.List;
import java.util.UUID;

import br.com.conectse.projeto_conecte.recommendation.dto.UserCardResponse;
import br.com.conectse.projeto_conecte.recommendation.dto.UserPageResponse;
import br.com.conectse.projeto_conecte.recommendation.dto.PublicProfileResponse;

public interface DiscoveryService {

	UserPageResponse recommendations(UUID viewerId, Long areaId, Long skillId, Long cityId, Integer minCompatibility,
			int page, int size);

	UserPageResponse search(UUID viewerId, String query, Long areaId, Long skillId, Long cityId,
			String sort, int page, int size);

	UserCardResponse card(UUID viewerId, UUID targetId);

	PublicProfileResponse publicProfile(UUID viewerId, UUID targetId);

	List<UserCardResponse> favorites(UUID viewerId);
}
