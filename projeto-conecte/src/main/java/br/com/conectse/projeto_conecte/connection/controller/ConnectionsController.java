package br.com.conectse.projeto_conecte.connection.controller;

import java.util.UUID;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import br.com.conectse.projeto_conecte.connection.dto.ConnectionRequest;
import br.com.conectse.projeto_conecte.connection.dto.ConnectionResponse;
import br.com.conectse.projeto_conecte.connection.dto.ConnectionPageResponse;
import br.com.conectse.projeto_conecte.security.AuthenticatedUser;
import br.com.conectse.projeto_conecte.connection.service.ConnectionService;

@RestController
@RequestMapping("/api/v1/connections")
@SecurityRequirement(name = "bearerAuth")
public class ConnectionsController {

	private final ConnectionService connectionService;

	public ConnectionsController(ConnectionService connectionService) {
		this.connectionService = connectionService;
	}

	@PostMapping
	public ResponseEntity<ConnectionResponse> request(
			@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody ConnectionRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(connectionService.request(user.id(), request));
	}

	@PatchMapping("/{id}/accept")
	public ConnectionResponse accept(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
		return connectionService.accept(user.id(), id);
	}

	@PatchMapping("/{id}/reject")
	public ConnectionResponse reject(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
		return connectionService.reject(user.id(), id);
	}

	@PatchMapping("/{id}/cancel")
	public ConnectionResponse cancel(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
		return connectionService.cancel(user.id(), id);
	}

	@GetMapping
	public ConnectionPageResponse connections(
			@AuthenticationPrincipal AuthenticatedUser user,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return connectionService.connections(user.id(), page, size);
	}

	@GetMapping("/requests")
	public ConnectionPageResponse requests(
			@AuthenticationPrincipal AuthenticatedUser user,
			@RequestParam String direction,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return connectionService.requests(user.id(), direction, page, size);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> remove(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
		connectionService.remove(user.id(), id);
		return ResponseEntity.noContent().build();
	}
}
