package br.com.conectse.projeto_conecte.controller;

import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import br.com.conectse.projeto_conecte.dto.message.ConversationResponse;
import br.com.conectse.projeto_conecte.dto.message.ConversationPageResponse;
import br.com.conectse.projeto_conecte.dto.message.MessagePageResponse;
import br.com.conectse.projeto_conecte.dto.message.MessageResponse;
import br.com.conectse.projeto_conecte.dto.message.OpenConversationRequest;
import br.com.conectse.projeto_conecte.dto.message.SendMessageRequest;
import br.com.conectse.projeto_conecte.security.AuthenticatedUser;
import br.com.conectse.projeto_conecte.service.MessageService;

@RestController
@RequestMapping("/api/v1")
public class MessagesController {

	private final MessageService messageService;

	public MessagesController(MessageService messageService) {
		this.messageService = messageService;
	}

	@GetMapping("/conversations")
	public ConversationPageResponse conversations(
			@AuthenticationPrincipal AuthenticatedUser user,
			@RequestParam(required = false) Boolean unread,
			@RequestParam(required = false) String q,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return messageService.conversations(user.id(), unread, q, page, size);
	}

	@PostMapping("/conversations")
	public ResponseEntity<ConversationResponse> openConversation(
			@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody OpenConversationRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(messageService.openConversation(user.id(), request.targetUserId()));
	}

	@GetMapping("/conversations/{id}/messages")
	public MessagePageResponse messages(
			@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable UUID id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "30") int size) {
		return messageService.messages(user.id(), id, page, size);
	}

	@PostMapping("/conversations/{id}/messages")
	public MessageResponse send(
			@AuthenticationPrincipal AuthenticatedUser user,
			@PathVariable UUID id,
			@Valid @RequestBody SendMessageRequest request) {
		return messageService.send(user.id(), id, request.content());
	}

	@PatchMapping("/conversations/{id}/read")
	public ResponseEntity<Void> markRead(
			@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
		messageService.markRead(user.id(), id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/messages/unread-count")
	public long unreadCount(@AuthenticationPrincipal AuthenticatedUser user) {
		return messageService.unreadCount(user.id());
	}
}
