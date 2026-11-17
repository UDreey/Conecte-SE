package br.com.conectse.projeto_conecte.service;

import java.util.List;
import java.util.UUID;

import br.com.conectse.projeto_conecte.recommendation.dto.UserCardResponse;

public interface FavoriteService {

	void add(UUID ownerId, UUID targetId);

	void remove(UUID ownerId, UUID targetId);

	List<UserCardResponse> list(UUID ownerId);
}
