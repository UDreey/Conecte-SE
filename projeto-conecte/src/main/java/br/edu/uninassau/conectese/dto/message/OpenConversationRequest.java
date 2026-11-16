package br.edu.uninassau.conectese.dto.message;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record OpenConversationRequest(@NotNull UUID targetUserId) {
}
