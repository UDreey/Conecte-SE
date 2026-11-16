package br.edu.uninassau.conectese.service;

import java.util.List;
import java.util.UUID;

import br.edu.uninassau.conectese.dto.recommendation.UserCardResponse;

public interface FavoriteService {

	void add(UUID ownerId, UUID targetId);

	void remove(UUID ownerId, UUID targetId);

	List<UserCardResponse> list(UUID ownerId);
}
