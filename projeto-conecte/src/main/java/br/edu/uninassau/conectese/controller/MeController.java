package br.edu.uninassau.conectese.controller;

import java.util.UUID;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.edu.uninassau.conectese.dto.profile.MeResponse;
import br.edu.uninassau.conectese.dto.profile.NeedsStepRequest;
import br.edu.uninassau.conectese.dto.profile.ProfileStepRequest;
import br.edu.uninassau.conectese.dto.profile.SkillsStepRequest;
import br.edu.uninassau.conectese.security.AuthenticatedUser;
import br.edu.uninassau.conectese.service.OnboardingService;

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
