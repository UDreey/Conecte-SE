package br.edu.uninassau.conectese.service;

import java.util.UUID;

import br.edu.uninassau.conectese.dto.ai.CompatibilityExplanationResponse;
import br.edu.uninassau.conectese.dto.ai.ConnectionMessageSuggestionResponse;

public interface AiService {

	CompatibilityExplanationResponse explainCompatibility(UUID userId, UUID targetUserId);

	ConnectionMessageSuggestionResponse suggestConnectionMessages(UUID userId, UUID targetUserId);
}
