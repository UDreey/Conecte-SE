package br.com.conectse.projeto_conecte.ai;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OpenAiCompatibleAiClient implements AiClient {

	private final RestClient restClient;
	private final AiProperties properties;

	public OpenAiCompatibleAiClient(RestClient aiRestClient, AiProperties properties) {
		this.restClient = aiRestClient;
		this.properties = properties;
	}

	@Override
	public String complete(String systemPrompt, String userPrompt) {
		if (properties.apiKey() == null || properties.apiKey().isBlank()) {
			throw new AiProviderException("A chave do provedor de IA não foi configurada.");
		}
		AiProviderException firstFailure = null;
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				CompletionResponse response = restClient.post()
						.uri("/chat/completions")
						.header("Authorization", "Bearer " + properties.apiKey())
						.contentType(MediaType.APPLICATION_JSON)
						.body(new CompletionRequest(
								properties.model(),
								List.of(
										new ChatMessage("system", systemPrompt),
										new ChatMessage("user", userPrompt)),
								0.4,
								400))
						.retrieve()
						.body(CompletionResponse.class);
				if (response == null || response.choices() == null || response.choices().isEmpty()
						|| response.choices().get(0).message() == null
						|| response.choices().get(0).message().content() == null
						|| response.choices().get(0).message().content().isBlank()) {
					throw new AiProviderException("O provedor de IA retornou uma resposta vazia.");
				}
				return response.choices().get(0).message().content().trim();
			} catch (RestClientException exception) {
				AiProviderException failure = new AiProviderException(
						"Não foi possível consultar o provedor de IA.", exception);
				if (firstFailure == null) {
					firstFailure = failure;
				} else {
					firstFailure.addSuppressed(failure);
				}
			}
		}
		throw firstFailure;
	}

	private record CompletionRequest(String model, List<ChatMessage> messages, double temperature, int max_tokens) {
	}

	private record ChatMessage(String role, String content) {
	}

	private record CompletionResponse(List<Choice> choices) {
	}

	private record Choice(ChatMessage message) {
	}
}
