package br.com.conectse.projeto_conecte.connection.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConnectionRequest(@NotNull UUID targetUserId, @Size(max = 250) String message) {
}
