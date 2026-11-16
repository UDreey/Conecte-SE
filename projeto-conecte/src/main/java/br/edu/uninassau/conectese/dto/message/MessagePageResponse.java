package br.edu.uninassau.conectese.dto.message;

import java.util.List;

public record MessagePageResponse(List<MessageResponse> content, long totalElements, int page, int size) {
}
