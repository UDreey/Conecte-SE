package br.com.conectse.projeto_conecte.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.conectse.projeto_conecte.ai.AiClient;
import br.com.conectse.projeto_conecte.ai.AiProviderException;
import br.com.conectse.projeto_conecte.ai.AiRateLimiter;
import br.com.conectse.projeto_conecte.dto.ai.CompatibilityExplanationResponse;
import br.com.conectse.projeto_conecte.dto.ai.ConnectionMessageSuggestionResponse;
import br.com.conectse.projeto_conecte.recommendation.dto.CompatibilityResult;
import br.com.conectse.projeto_conecte.recommendation.service.CompatibilityCalculator;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.model.entity.AiInteractionEntity;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.model.enums.UserRole;
import br.com.conectse.projeto_conecte.repository.AiInteractionRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;

@Service
public class AiServiceImpl implements AiService {

	private static final Logger LOGGER = LoggerFactory.getLogger(AiServiceImpl.class);

	private final AiClient aiClient;
	private final AiRateLimiter rateLimiter;
	private final ContentModerationService moderationService;
	private final UserRepository userRepository;
	private final AiInteractionRepository interactionRepository;
	private final CompatibilityCalculator compatibilityCalculator;
	private final Clock clock;
	private final Resource explanationPrompt;
	private final Resource messagePrompt;

	public AiServiceImpl(
			AiClient aiClient,
			AiRateLimiter rateLimiter,
			ContentModerationService moderationService,
			UserRepository userRepository,
			AiInteractionRepository interactionRepository,
			CompatibilityCalculator compatibilityCalculator,
			Clock clock,
			@Value("classpath:prompts/compatibility-explanation.txt") Resource explanationPrompt,
			@Value("classpath:prompts/connection-message-suggestion.txt") Resource messagePrompt) {
		this.aiClient = aiClient;
		this.rateLimiter = rateLimiter;
		this.moderationService = moderationService;
		this.userRepository = userRepository;
		this.interactionRepository = interactionRepository;
		this.compatibilityCalculator = compatibilityCalculator;
		this.clock = clock;
		this.explanationPrompt = explanationPrompt;
		this.messagePrompt = messagePrompt;
	}

	@Override
	@Transactional
	public CompatibilityExplanationResponse explainCompatibility(UUID userId, UUID targetUserId) {
		UserEntity viewer = getUser(userId);
		UserEntity target = getTarget(viewer, targetUserId);
		rateLimiter.checkAndRecord(userId);
		CompatibilityResult compatibility = compatibilityCalculator.calculate(viewer, target);
		String input = profileFacts("Pessoa 1", viewer) + "\n" + profileFacts("Pessoa 2", target)
				+ "\nPontos de compatibilidade calculados: " + String.join("; ", compatibility.reasons());
		Generation<String> generation = generate(
				userId,
				"compatibility_explanation",
				readPrompt(explanationPrompt),
				input,
				() -> fallbackExplanation(compatibility));
		return new CompatibilityExplanationResponse(
				compatibility.score(), compatibility.reasons(), generation.value());
	}

	@Override
	@Transactional
	public ConnectionMessageSuggestionResponse suggestConnectionMessages(UUID userId, UUID targetUserId) {
		UserEntity viewer = getUser(userId);
		UserEntity target = getTarget(viewer, targetUserId);
		rateLimiter.checkAndRecord(userId);
		CompatibilityResult compatibility = compatibilityCalculator.calculate(viewer, target);
		String input = profileFacts("Pessoa que inicia a conversa", viewer) + "\n"
				+ profileFacts("Pessoa que receberá a mensagem", target)
				+ "\nPontos em comum: " + String.join("; ", compatibility.reasons());
		Generation<List<String>> generation = generate(
				userId,
				"connection_message_suggestion",
				readPrompt(messagePrompt),
				input,
				() -> fallbackMessages(viewer, target, compatibility));
		return new ConnectionMessageSuggestionResponse(generation.value());
	}

	private <T> Generation<T> generate(
			UUID userId, String feature, String systemPrompt, String input, java.util.function.Supplier<T> fallback) {
		long startedAt = System.nanoTime();
		String status = "SUCCESS";
		T value;
		try {
			String response = aiClient.complete(systemPrompt, input);
			value = parseOutput(feature, response);
			if (value == null || !isAllowed(response)) {
				value = fallback.get();
				status = "FALLBACK";
			}
		} catch (AiProviderException exception) {
			LOGGER.warn("IA indisponível para a funcionalidade {}. Usando resposta determinística.", feature);
			value = fallback.get();
			status = "FALLBACK";
		}
		long latency = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
		UserEntity user = getUser(userId);
		interactionRepository.save(new AiInteractionEntity(user, feature, status, latency, clock.instant()));
		return new Generation<>(value, status);
	}

	@SuppressWarnings("unchecked")
	private <T> T parseOutput(String feature, String response) {
		if (response == null || response.isBlank()) {
			return null;
		}
		if ("compatibility_explanation".equals(feature)) {
			List<String> sentences = splitSentences(response);
			return sentences.size() < 2 ? null : (T) String.join(" ", sentences.subList(0, Math.min(3, sentences.size())));
		}
		List<String> suggestions = response.lines()
				.map(String::trim)
				.map(line -> line.replaceFirst("^(?:[-*•]|\\d+[.)])\\s*", ""))
				.map(line -> line.replaceAll("^[\"“”]+|[\"“”]+$", "").trim())
				.filter(line -> !line.isBlank() && line.length() <= 250)
				.limit(3)
				.toList();
		return suggestions.isEmpty() ? null : (T) suggestions;
	}

	private List<String> splitSentences(String response) {
		List<String> sentences = new ArrayList<>();
		for (String sentence : response.trim().split("(?<=[.!?])\\s+")) {
			String normalized = sentence.trim();
			if (!normalized.isBlank()) {
				sentences.add(normalized);
			}
		}
		return sentences;
	}

	private boolean isAllowed(String response) {
		try {
			moderationService.requireAllowed(response);
			return true;
		} catch (ApiException exception) {
			if (exception.getStatus() != HttpStatus.UNPROCESSABLE_ENTITY) {
				throw exception;
			}
			return false;
		}
	}

	private UserEntity getUser(UUID userId) {
		return userRepository.findByIdAndDeletedAtIsNull(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Usuário não encontrado."));
	}

	private UserEntity getTarget(UserEntity viewer, UUID targetUserId) {
		if (viewer.getRole() != UserRole.CLIENTE) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ROLE_ACTION_FORBIDDEN",
					"Somente clientes podem consultar profissionais.");
		}
		if (viewer.getId().equals(targetUserId)) {
			throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "SELF_AI_REQUEST",
					"Escolha outra pessoa para gerar esta sugestão.");
		}
		return userRepository.findByIdAndRoleAndDeletedAtIsNull(targetUserId, UserRole.PROFISSIONAL)
				.filter(UserEntity::isOnboardingCompleted)
				.or(() -> userRepository.findProfilesForDiscovery(viewer.getId(), UserRole.PROFISSIONAL).stream()
						.filter(user -> user.getId().equals(targetUserId))
						.findFirst())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Perfil não encontrado."));
	}

	private String profileFacts(String label, UserEntity user) {
		var profile = user.getProfile();
		return label + ": nome de exibição=" + profile.getDisplayName()
				+ "; áreas=" + names(user.getAreas().stream().map(area -> area.getName()).toList())
				+ "; habilidades=" + names(user.getSkills().stream().map(skill -> skill.getName()).toList())
				+ "; objetivos=" + names(user.getGoals().stream().map(goal -> goal.getName()).toList());
	}

	private String names(List<String> values) {
		return values.isEmpty() ? "não informado" : String.join(", ", values);
	}

	private String fallbackExplanation(CompatibilityResult compatibility) {
		String common = compatibility.reasons().isEmpty()
				? "Vocês podem conversar para conhecer melhor as experiências um do outro"
				: "Vocês têm em comum " + String.join(", ", compatibility.reasons());
		return common + ". Uma conversa pode ser um bom começo para trocar conhecimentos e ideias.";
	}

	private List<String> fallbackMessages(
			UserEntity viewer, UserEntity target, CompatibilityResult compatibility) {
		String targetName = target.getProfile().getDisplayName().split("\\s+")[0];
		String topic = compatibility.sharedSkills().stream().findFirst()
				.or(() -> compatibility.sharedAreas().stream().findFirst())
				.orElse("nossos interesses");
		return List.of(
				"Olá, " + targetName + "! Vi que temos interesse em " + topic + ". Podemos conversar?",
				"Olá, " + targetName + "! Gostaria de conhecer um pouco mais sobre sua experiência.",
				"Olá, " + targetName + "! Acho que podemos trocar boas ideias. Tudo bem conversarmos?");
	}

	private String readPrompt(Resource resource) {
		try (var input = resource.getInputStream()) {
			return new String(input.readAllBytes(), StandardCharsets.UTF_8);
		} catch (IOException exception) {
			throw new IllegalStateException("Não foi possível carregar o prompt de IA.", exception);
		}
	}

	private record Generation<T>(T value, String status) {
	}
}
