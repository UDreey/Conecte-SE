package br.edu.uninassau.conectese.dto.connection;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConnectionRequest(@NotNull UUID targetUserId, @Size(max = 250) String message) {
}
