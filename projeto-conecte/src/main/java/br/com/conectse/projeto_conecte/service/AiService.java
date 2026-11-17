package br.com.conectse.projeto_conecte.service;

import java.util.UUID;

import br.com.conectse.projeto_conecte.dto.ai.CompatibilityExplanationResponse;
import br.com.conectse.projeto_conecte.dto.ai.ConnectionMessageSuggestionResponse;

public interface AiService {

	CompatibilityExplanationResponse explainCompatibility(UUID userId, UUID targetUserId);

	ConnectionMessageSuggestionResponse suggestConnectionMessages(UUID userId, UUID targetUserId);
}
