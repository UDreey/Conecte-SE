package br.edu.uninassau.conectese.service;

import java.util.List;
import java.util.UUID;

import br.edu.uninassau.conectese.dto.message.ConversationResponse;
import br.edu.uninassau.conectese.dto.message.MessagePageResponse;
import br.edu.uninassau.conectese.dto.message.MessageResponse;

public interface MessageService {

	ConversationResponse openConversation(UUID userId, UUID targetUserId);

	List<ConversationResponse> conversations(UUID userId, Boolean unread, String query, int page, int size);

	MessagePageResponse messages(UUID userId, UUID conversationId, int page, int size);

	MessageResponse send(UUID userId, UUID conversationId, String content);

	void markRead(UUID userId, UUID conversationId);

	long unreadCount(UUID userId);
}
