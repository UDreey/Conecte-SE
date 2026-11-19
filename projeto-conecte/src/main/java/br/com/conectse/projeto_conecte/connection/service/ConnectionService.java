package br.com.conectse.projeto_conecte.connection.service;

import java.util.UUID;

import br.com.conectse.projeto_conecte.connection.dto.ConnectionPageResponse;
import br.com.conectse.projeto_conecte.connection.dto.ConnectionRequest;
import br.com.conectse.projeto_conecte.connection.dto.ConnectionResponse;

public interface ConnectionService {

	ConnectionResponse request(UUID requesterId, ConnectionRequest request);

	ConnectionResponse accept(UUID userId, UUID connectionId);

	ConnectionResponse reject(UUID userId, UUID connectionId);

	ConnectionResponse cancel(UUID userId, UUID connectionId);

	void remove(UUID userId, UUID connectionId);

	ConnectionPageResponse connections(UUID userId, int page, int size);

	ConnectionPageResponse requests(UUID userId, String direction, int page, int size);
}
