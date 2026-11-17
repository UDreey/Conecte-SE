package br.edu.uninassau.conectese.controller;

import java.util.UUID;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import br.edu.uninassau.conectese.dto.recommendation.UserCardResponse;
import br.edu.uninassau.conectese.dto.recommendation.UserPageResponse;
import br.edu.uninassau.conectese.dto.profile.PublicProfileResponse;
import br.edu.uninassau.conectese.security.AuthenticatedUser;
import br.edu.uninassau.conectese.service.DiscoveryService;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = "bearerAuth")
public class DiscoveryController {

	private final DiscoveryService discoveryService;

	public DiscoveryController(DiscoveryService discoveryService) {
		this.discoveryService = discoveryService;
	}

	@GetMapping("/recommendations")
	public UserPageResponse recommendations(
			@AuthenticationPrincipal AuthenticatedUser user,
			@RequestParam(required = false) Long areaId,
			@RequestParam(required = false) Long skillId,
			@RequestParam(required = false) Long cityId,
			@RequestParam(required = false) Integer minCompatibility,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "12") int size) {
		return discoveryService.recommendations(
				user.id(), areaId, skillId, cityId, minCompatibility, page, size);
	}

	@GetMapping("/users")
	public UserPageResponse search(
			@AuthenticationPrincipal AuthenticatedUser user,
			@RequestParam(required = false) String q,
			@RequestParam(required = false) Long areaId,
			@RequestParam(required = false) Long skillId,
			@RequestParam(required = false) Long cityId,
			@RequestParam(defaultValue = "recent") String sort,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "12") int size) {
		return discoveryService.search(user.id(), q, areaId, skillId, cityId, sort, page, size);
	}

	@GetMapping("/users/{id}")
	public PublicProfileResponse publicProfile(
			@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
		return discoveryService.publicProfile(user.id(), id);
	}
}
