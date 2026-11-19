package br.com.conectse.projeto_conecte.connection.service;

import java.time.Clock;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.conectse.projeto_conecte.service.ContentModerationService;
import br.com.conectse.projeto_conecte.connection.dto.ConnectionPersonResponse;
import br.com.conectse.projeto_conecte.connection.dto.ConnectionRequest;
import br.com.conectse.projeto_conecte.connection.dto.ConnectionResponse;
import br.com.conectse.projeto_conecte.connection.dto.ConnectionPageResponse;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.connection.domain.ConnectionEntity;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.connection.domain.ConnectionStatus;
import br.com.conectse.projeto_conecte.model.enums.UserRole;
import br.com.conectse.projeto_conecte.connection.repository.ConnectionRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;

@Service
public class ConnectionServiceImpl implements ConnectionService {

	private final ConnectionRepository connectionRepository;
	private final UserRepository userRepository;
	private final Clock clock;
	private final ContentModerationService moderationService;

	public ConnectionServiceImpl(
			ConnectionRepository connectionRepository,
			UserRepository userRepository,
			Clock clock,
			ContentModerationService moderationService) {
		this.connectionRepository = connectionRepository;
		this.userRepository = userRepository;
		this.clock = clock;
		this.moderationService = moderationService;
	}

	@Override
	@Transactional
	public ConnectionResponse request(UUID requesterId, ConnectionRequest request) {
		if (requesterId.equals(request.targetUserId())) {
			throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "SELF_CONNECTION",
					"Não é possível enviar uma solicitação para si mesmo.");
		}
		UserEntity requester = getActiveUser(requesterId);
		requireRole(requester, UserRole.CLIENTE, "Somente clientes podem solicitar conexão com profissionais.");
		UserEntity receiver = userRepository.findByIdAndRoleAndDeletedAtIsNull(
						request.targetUserId(), UserRole.PROFISSIONAL)
				.filter(user -> user.isOnboardingCompleted())
				.or(() -> userRepository.findProfilesForDiscovery(requesterId, UserRole.PROFISSIONAL).stream()
						.filter(user -> user.getId().equals(request.targetUserId()))
						.findFirst())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND",
						"Perfil não encontrado."));
		String message = request.message() == null || request.message().isBlank()
				? null : request.message().trim();
		moderationService.requireAllowed(message);
		ConnectionEntity connection = connectionRepository.findPair(requesterId, receiver.getId())
				.map(existing -> {
					if (existing.getStatus() == ConnectionStatus.PENDENTE
							|| existing.getStatus() == ConnectionStatus.ACEITA) {
						throw new ApiException(HttpStatus.CONFLICT, "CONNECTION_ALREADY_EXISTS",
								"Já existe uma solicitação pendente ou uma conexão com esta pessoa.");
					}
					existing.restart(requester, receiver, message, clock.instant());
					return existing;
				})
				.orElseGet(() -> new ConnectionEntity(requester, receiver, message, clock.instant()));
		return response(connectionRepository.save(connection), requesterId);
	}

	@Override
	@Transactional
	public ConnectionResponse accept(UUID userId, UUID connectionId) {
		ConnectionEntity connection = getConnection(connectionId);
		requirePending(connection);
		requireReceiver(userId, connection);
		requireRole(connection.getReceiver(), UserRole.PROFISSIONAL,
				"Somente profissionais podem aceitar solicitações de conexão.");
		connection.accept(clock.instant());
		return response(connection, userId);
	}

	@Override
	@Transactional
	public ConnectionResponse reject(UUID userId, UUID connectionId) {
		ConnectionEntity connection = getConnection(connectionId);
		requirePending(connection);
		requireReceiver(userId, connection);
		requireRole(connection.getReceiver(), UserRole.PROFISSIONAL,
				"Somente profissionais podem responder às solicitações de conexão.");
		connection.reject(clock.instant());
		return response(connection, userId);
	}

	@Override
	@Transactional
	public ConnectionResponse cancel(UUID userId, UUID connectionId) {
		requireRole(getActiveUser(userId), UserRole.CLIENTE, "Somente clientes podem cancelar solicitações.");
		ConnectionEntity connection = getConnection(connectionId);
		requirePending(connection);
		if (!connection.getRequester().getId().equals(userId)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "CONNECTION_ACTION_FORBIDDEN",
					"Somente quem enviou a solicitação pode cancelá-la.");
		}
		connection.cancel(clock.instant());
		return response(connection, userId);
	}

	@Override
	@Transactional
	public void remove(UUID userId, UUID connectionId) {
		ConnectionEntity connection = getConnection(connectionId);
		boolean participant = connection.getRequester().getId().equals(userId)
				|| connection.getReceiver().getId().equals(userId);
		if (!participant) {
			throw new ApiException(HttpStatus.FORBIDDEN, "CONNECTION_ACTION_FORBIDDEN",
					"Você não participa desta conexão.");
		}
		if (connection.getStatus() != ConnectionStatus.ACEITA) {
			throw new ApiException(HttpStatus.CONFLICT, "CONNECTION_NOT_ACCEPTED",
					"Somente conexões aceitas podem ser desfeitas.");
		}
		connectionRepository.delete(connection);
	}

	@Override
	@Transactional(readOnly = true)
	public ConnectionPageResponse connections(UUID userId, int page, int size) {
		validatePage(page, size);
		var result = connectionRepository.findForUserPage(
				userId, ConnectionStatus.ACEITA,
				PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
		return new ConnectionPageResponse(
				result.getContent().stream().map(connection -> response(connection, userId)).toList(),
				result.getTotalElements(), page, size);
	}

	@Override
	@Transactional(readOnly = true)
	public ConnectionPageResponse requests(UUID userId, String direction, int page, int size) {
		validatePage(page, size);
		if (!"received".equals(direction) && !"sent".equals(direction)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DIRECTION",
					"Direção deve ser 'received' ou 'sent'.");
		}
		UserRole requiredRole = "received".equals(direction) ? UserRole.PROFISSIONAL : UserRole.CLIENTE;
		requireRole(getActiveUser(userId), requiredRole,
				"Profissionais consultam solicitações recebidas; clientes consultam as enviadas.");
		var result = connectionRepository.findForUserPage(
				userId, ConnectionStatus.PENDENTE,
				PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
		return new ConnectionPageResponse(
				result.getContent().stream()
				.filter(connection -> "received".equals(direction)
						? connection.getReceiver().getId().equals(userId)
						: connection.getRequester().getId().equals(userId))
				.map(connection -> response(connection, userId))
				.toList(),
				result.getTotalElements(), page, size);
	}

	private void validatePage(int page, int size) {
		if (page < 0 || size < 1 || size > 100) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PAGE",
					"Página deve ser positiva e o tamanho deve estar entre 1 e 100.");
		}
	}

	private void requirePending(ConnectionEntity connection) {
		if (connection.getStatus() != ConnectionStatus.PENDENTE) {
			throw new ApiException(HttpStatus.CONFLICT, "CONNECTION_NOT_PENDING",
					"A solicitação não está mais pendente.");
		}
	}

	private void requireReceiver(UUID userId, ConnectionEntity connection) {
		if (!connection.getReceiver().getId().equals(userId)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "CONNECTION_ACTION_FORBIDDEN",
					"Somente quem recebeu a solicitação pode responder.");
		}
	}

	private void requireRole(UserEntity user, UserRole role, String message) {
		if (user.getRole() != role) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ROLE_ACTION_FORBIDDEN", message);
		}
	}

	private ConnectionEntity getConnection(UUID connectionId) {
		return connectionRepository.findById(connectionId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CONNECTION_NOT_FOUND",
						"Solicitação ou conexão não encontrada."));
	}

	private UserEntity getActiveUser(UUID userId) {
		return userRepository.findByIdAndDeletedAtIsNull(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND",
						"Usuário não encontrado."));
	}

	private ConnectionResponse response(ConnectionEntity connection, UUID viewerId) {
		UserEntity other = connection.getRequester().getId().equals(viewerId)
				? connection.getReceiver() : connection.getRequester();
		var profile = other.getProfile();
		return new ConnectionResponse(
				connection.getId(),
				connection.getStatus(),
				connection.getMessage(),
				connection.getCreatedAt(),
				new ConnectionPersonResponse(
						other.getId(),
						other.getRole(),
						profile.getDisplayName(),
						profile.getHeadline(),
						profile.getCity().getName(),
						profile.getPhotoPath()));
	}
}
