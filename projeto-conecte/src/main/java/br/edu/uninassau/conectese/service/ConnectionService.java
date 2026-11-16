package br.edu.uninassau.conectese.service;

import java.util.List;
import java.util.UUID;

import br.edu.uninassau.conectese.dto.connection.ConnectionRequest;
import br.edu.uninassau.conectese.dto.connection.ConnectionResponse;

public interface ConnectionService {

	ConnectionResponse request(UUID requesterId, ConnectionRequest request);

	ConnectionResponse accept(UUID userId, UUID connectionId);

	ConnectionResponse reject(UUID userId, UUID connectionId);

	ConnectionResponse cancel(UUID userId, UUID connectionId);

	void remove(UUID userId, UUID connectionId);

	List<ConnectionResponse> connections(UUID userId);

	List<ConnectionResponse> requests(UUID userId, String direction);
}
