package br.com.conectse.projeto_conecte.controller;

import java.util.UUID;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.conectse.projeto_conecte.dto.profile.MeResponse;
import br.com.conectse.projeto_conecte.dto.profile.NeedsStepRequest;
import br.com.conectse.projeto_conecte.dto.profile.ProfileStepRequest;
import br.com.conectse.projeto_conecte.dto.profile.SkillsStepRequest;
import br.com.conectse.projeto_conecte.security.AuthenticatedUser;
import br.com.conectse.projeto_conecte.service.OnboardingService;

@RestController
@RequestMapping("/api/v1/me")
@SecurityRequirement(name = "bearerAuth")
public class MeController {

	private final OnboardingService onboardingService;

	public MeController(OnboardingService onboardingService) {
		this.onboardingService = onboardingService;
	}

	@GetMapping
	public MeResponse getMe(@AuthenticationPrincipal AuthenticatedUser user) {
		return onboardingService.getMe(user.id());
	}

	@PutMapping("/profile")
	public MeResponse updateProfile(
			@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody ProfileStepRequest request) {
		return onboardingService.updateProfile(user.id(), request);
	}

	@PutMapping("/skills")
	public MeResponse updateSkills(
			@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody SkillsStepRequest request) {
		return onboardingService.updateSkills(user.id(), request);
	}

	@PutMapping("/needs")
	public MeResponse updateNeeds(
			@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody NeedsStepRequest request) {
		return onboardingService.updateNeeds(user.id(), request);
	}
}
