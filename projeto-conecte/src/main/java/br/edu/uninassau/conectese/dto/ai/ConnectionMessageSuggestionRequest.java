package br.edu.uninassau.conectese.dto.ai;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record ConnectionMessageSuggestionRequest(@NotNull UUID targetUserId) {
}
