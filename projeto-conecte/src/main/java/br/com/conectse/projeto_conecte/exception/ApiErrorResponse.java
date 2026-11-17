package br.com.conectse.projeto_conecte.exception;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
		Instant timestamp,
		int status,
		String code,
		String message,
		Map<String, String> fieldErrors) {
}
