package br.com.conectse.projeto_conecte.controller;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.conectse.projeto_conecte.recommendation.dto.UserCardResponse;
import br.com.conectse.projeto_conecte.security.AuthenticatedUser;
import br.com.conectse.projeto_conecte.service.FavoriteService;

@RestController
@RequestMapping("/api/v1/favorites")
@SecurityRequirement(name = "bearerAuth")
public class FavoritesController {

	private final FavoriteService favoriteService;

	public FavoritesController(FavoriteService favoriteService) {
		this.favoriteService = favoriteService;
	}

	@GetMapping
	public List<UserCardResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
		return favoriteService.list(user.id());
	}

	@PostMapping("/{userId}")
	public ResponseEntity<Void> add(
			@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID userId) {
		favoriteService.add(user.id(), userId);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}

	@DeleteMapping("/{userId}")
	public ResponseEntity<Void> remove(
			@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID userId) {
		favoriteService.remove(user.id(), userId);
		return ResponseEntity.noContent().build();
	}
}
