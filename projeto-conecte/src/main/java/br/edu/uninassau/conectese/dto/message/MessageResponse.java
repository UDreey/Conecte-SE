package br.edu.uninassau.conectese.dto.message;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(UUID id, UUID senderId, String content, Instant createdAt, Instant readAt) {
}
