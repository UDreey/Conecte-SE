package br.com.conectse.projeto_conecte.dto.message;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record OpenConversationRequest(@NotNull UUID targetUserId) {
}
