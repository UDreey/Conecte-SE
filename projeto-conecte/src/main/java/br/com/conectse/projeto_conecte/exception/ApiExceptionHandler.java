package br.com.conectse.projeto_conecte.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ApiErrorResponse> handleApiException(ApiException exception) {
		return response(exception.getStatus(), exception.getCode(), exception.getMessage(), Map.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		exception.getBindingResult().getFieldErrors().forEach(error ->
				fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
		return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Há campos inválidos.", fieldErrors);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		exception.getConstraintViolations().forEach(violation ->
				fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage()));
		return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Há campos inválidos.", fieldErrors);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleUnreadableMessage() {
		return response(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "O corpo da requisição está inválido.", Map.of());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiErrorResponse> handleDataIntegrity(DataIntegrityViolationException exception) {
		LOGGER.warn("Violação de integridade ao processar a requisição.", exception);
		return response(HttpStatus.CONFLICT, "DATA_CONFLICT",
				"O recurso viola uma restrição única ou de integridade.", Map.of());
	}

	@ExceptionHandler(OptimisticLockingFailureException.class)
	public ResponseEntity<ApiErrorResponse> handleOptimisticLock(OptimisticLockingFailureException exception) {
		return response(HttpStatus.CONFLICT, "CONCURRENT_UPDATE",
				"O recurso foi alterado por outra requisição. Tente novamente.", Map.of());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception exception) {
		LOGGER.error("Erro inesperado ao processar a requisição.", exception);
		return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
				"Ocorreu um erro interno. Tente novamente mais tarde.", Map.of());
	}

	private ResponseEntity<ApiErrorResponse> response(
			HttpStatus status, String code, String message, Map<String, String> fieldErrors) {
		return ResponseEntity.status(status).body(new ApiErrorResponse(
				Instant.now(), status.value(), code, message, fieldErrors));
	}
}
