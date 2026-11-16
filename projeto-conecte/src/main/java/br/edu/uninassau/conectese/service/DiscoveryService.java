package br.edu.uninassau.conectese.service;

import java.util.List;
import java.util.UUID;

import br.edu.uninassau.conectese.dto.recommendation.UserCardResponse;
import br.edu.uninassau.conectese.dto.recommendation.UserPageResponse;
import br.edu.uninassau.conectese.dto.profile.PublicProfileResponse;

public interface DiscoveryService {

	UserPageResponse recommendations(UUID viewerId, Long areaId, Long skillId, Long cityId, Integer minCompatibility,
			int page, int size);

	UserPageResponse search(UUID viewerId, String query, Long areaId, Long skillId, Long cityId,
			String sort, int page, int size);

	UserCardResponse card(UUID viewerId, UUID targetId);

	PublicProfileResponse publicProfile(UUID viewerId, UUID targetId);

	List<UserCardResponse> favorites(UUID viewerId);
}
