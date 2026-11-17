package br.com.conectse.projeto_conecte.controller;

import java.util.UUID;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.conectse.projeto_conecte.dto.ai.CompatibilityExplanationResponse;
import br.com.conectse.projeto_conecte.dto.ai.ConnectionMessageSuggestionRequest;
import br.com.conectse.projeto_conecte.dto.ai.ConnectionMessageSuggestionResponse;
import br.com.conectse.projeto_conecte.security.AuthenticatedUser;
import br.com.conectse.projeto_conecte.service.AiService;

@RestController
@RequestMapping("/api/v1/ai")
@SecurityRequirement(name = "bearerAuth")
public class AiController {

	private final AiService aiService;

	public AiController(AiService aiService) {
		this.aiService = aiService;
	}

	@GetMapping("/compatibility-explanation/{userId}")
	public CompatibilityExplanationResponse explain(
			@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID userId) {
		return aiService.explainCompatibility(user.id(), userId);
	}

	@PostMapping("/connection-message-suggestion")
	public ConnectionMessageSuggestionResponse suggestMessage(
			@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody ConnectionMessageSuggestionRequest request) {
		return aiService.suggestConnectionMessages(user.id(), request.targetUserId());
	}
}
