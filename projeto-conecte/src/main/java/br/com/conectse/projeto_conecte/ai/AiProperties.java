package br.com.conectse.projeto_conecte.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ai")
public record AiProperties(
		String baseUrl,
		String apiKey,
		String model,
		long connectTimeoutSeconds,
		long readTimeoutSeconds) {
}
