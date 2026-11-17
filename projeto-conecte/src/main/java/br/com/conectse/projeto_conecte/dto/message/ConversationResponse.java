package br.com.conectse.projeto_conecte.dto.message;

import java.time.Instant;
import java.util.UUID;

public record ConversationResponse(
		UUID id,
		UUID otherUserId,
		String displayName,
		String photoPath,
		String lastMessage,
		Instant lastMessageAt,
		long unreadCount) {
}
