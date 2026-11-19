package br.com.conectse.projeto_conecte.service;

import java.util.List;
import java.util.UUID;

import br.com.conectse.projeto_conecte.dto.message.ConversationResponse;
import br.com.conectse.projeto_conecte.dto.message.MessagePageResponse;
import br.com.conectse.projeto_conecte.dto.message.MessageResponse;
import br.com.conectse.projeto_conecte.dto.message.ConversationPageResponse;

public interface MessageService {

	ConversationResponse openConversation(UUID userId, UUID targetUserId);

	ConversationPageResponse conversations(UUID userId, Boolean unread, String query, int page, int size);

	MessagePageResponse messages(UUID userId, UUID conversationId, int page, int size);

	MessageResponse send(UUID userId, UUID conversationId, String content);

	void markRead(UUID userId, UUID conversationId);

	long unreadCount(UUID userId);
}
