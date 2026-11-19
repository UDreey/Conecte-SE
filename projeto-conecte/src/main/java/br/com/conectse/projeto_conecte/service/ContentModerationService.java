package br.com.conectse.projeto_conecte.service;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import br.com.conectse.projeto_conecte.exception.ApiException;

@Service
public class ContentModerationService {

	private final Set<String> blockedPhrases;

	public ContentModerationService(@Value("${app.moderation.blocked-terms:}") String configuredPhrases) {
		Set<String> configured = Arrays.stream(configuredPhrases.split(","))
				.map(String::trim)
				.filter(phrase -> !phrase.isBlank())
				.map(this::normalize)
				.collect(Collectors.toSet());
		this.blockedPhrases = java.util.Collections.unmodifiableSet(configured);
	}

	public void requireAllowed(String content) {
		if (content == null || content.isBlank()) {
			return;
		}
		String normalizedContent = normalize(content);
		if (blockedPhrases.stream().anyMatch(phrase ->
				normalizedContent.matches(".*(^|[^a-z0-9])" + java.util.regex.Pattern.quote(phrase)
						+ "([^a-z0-9]|$).*"))) {
			throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "CONTENT_NOT_ALLOWED",
					"Este conteúdo não pode ser publicado. Revise o texto e tente novamente.");
		}
	}

	private String normalize(String value) {
		return Normalizer.normalize(value, Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "")
				.toLowerCase(Locale.ROOT);
	}
}
