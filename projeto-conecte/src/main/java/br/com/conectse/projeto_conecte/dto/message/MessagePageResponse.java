package br.com.conectse.projeto_conecte.dto.message;

import java.util.List;

public record MessagePageResponse(List<MessageResponse> content, long totalElements, int page, int size) {
}
