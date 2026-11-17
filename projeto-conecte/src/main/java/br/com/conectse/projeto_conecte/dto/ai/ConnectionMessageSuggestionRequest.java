package br.com.conectse.projeto_conecte.dto.ai;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record ConnectionMessageSuggestionRequest(@NotNull UUID targetUserId) {
}
