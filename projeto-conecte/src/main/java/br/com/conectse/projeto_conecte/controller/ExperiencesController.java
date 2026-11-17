package br.com.conectse.projeto_conecte.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.conectse.projeto_conecte.dto.profile.ExperienceRequest;
import br.com.conectse.projeto_conecte.dto.profile.ExperienceResponse;
import br.com.conectse.projeto_conecte.security.AuthenticatedUser;
import br.com.conectse.projeto_conecte.service.ExperienceService;

@RestController
@RequestMapping("/api/v1/me/experiences")
public class ExperiencesController {

	private final ExperienceService experienceService;

	public ExperiencesController(ExperienceService experienceService) {
		this.experienceService = experienceService;
	}

	@GetMapping
	public List<ExperienceResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
		return experienceService.list(user.id());
	}

	@PostMapping
	public ResponseEntity<ExperienceResponse> create(
			@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody ExperienceRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(experienceService.create(user.id(), request));
	}

	@PutMapping("/{id}")
	public ExperienceResponse update(
			@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable UUID id,
			@Valid @RequestBody ExperienceRequest request) {
		return experienceService.update(user.id(), id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(
			@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
		experienceService.delete(user.id(), id);
		return ResponseEntity.noContent().build();
	}
}
