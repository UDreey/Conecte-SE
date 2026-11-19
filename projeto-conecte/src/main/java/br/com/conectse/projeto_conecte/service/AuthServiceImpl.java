package br.com.conectse.projeto_conecte.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.conectse.projeto_conecte.dto.auth.AuthSessionResponse;
import br.com.conectse.projeto_conecte.dto.auth.LoginRequest;
import br.com.conectse.projeto_conecte.dto.auth.RefreshRequest;
import br.com.conectse.projeto_conecte.dto.auth.RegisterRequest;
import br.com.conectse.projeto_conecte.exception.ApiException;
import br.com.conectse.projeto_conecte.model.entity.RefreshTokenEntity;
import br.com.conectse.projeto_conecte.model.entity.UserEntity;
import br.com.conectse.projeto_conecte.repository.RefreshTokenRepository;
import br.com.conectse.projeto_conecte.repository.UserRepository;
import br.com.conectse.projeto_conecte.security.JwtService;

@Service
public class AuthServiceImpl implements AuthService {

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private final UserRepository userRepository;
	private final RefreshTokenRepository refreshTokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final LoginRateLimiter loginRateLimiter;
	private final Clock clock;

	public AuthServiceImpl(
			UserRepository userRepository,
			RefreshTokenRepository refreshTokenRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			LoginRateLimiter loginRateLimiter,
			Clock clock) {
		this.userRepository = userRepository;
		this.refreshTokenRepository = refreshTokenRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.loginRateLimiter = loginRateLimiter;
		this.clock = clock;
	}

	@Override
	@Transactional
	public AuthSessionResponse register(RegisterRequest request) {
		return register(request, "unknown");
	}

	@Override
	@Transactional
	public AuthSessionResponse register(RegisterRequest request, String clientAddress) {
		loginRateLimiter.check("register-ip:" + clientAddress);
		loginRateLimiter.check("register-email:" + normalizeEmail(request.email()));
		String email = normalizeEmail(request.email());
		if (userRepository.existsByEmailIgnoreCase(email)) {
			loginRateLimiter.recordFailure("register-ip:" + clientAddress);
			loginRateLimiter.recordFailure("register-email:" + email);
			throw new ApiException(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS",
					"Este e-mail já está cadastrado.");
		}
		UserEntity user = new UserEntity(
				request.fullName().trim(),
				email,
				passwordEncoder.encode(request.password()),
				request.role(),
				clock.instant(),
				request.termsVersion().trim());
		userRepository.save(user);
		loginRateLimiter.recordSuccess("register-ip:" + clientAddress);
		loginRateLimiter.recordSuccess("register-email:" + email);
		return issueSession(user);
	}

	@Override
	@Transactional
	public AuthSessionResponse login(LoginRequest request, String clientAddress) {
		String email = normalizeEmail(request.email());
		String ipKey = "login-ip:" + clientAddress;
		String emailKey = "login-email:" + email;
		loginRateLimiter.check(ipKey);
		loginRateLimiter.check(emailKey);
		UserEntity user = userRepository.findByEmailIgnoreCase(email)
				.filter(candidate -> candidate.getDeletedAt() == null)
				.orElse(null);
		if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			loginRateLimiter.recordFailure(ipKey);
			loginRateLimiter.recordFailure(emailKey);
			throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
					"E-mail ou senha inválidos.");
		}
		loginRateLimiter.recordSuccess(ipKey);
		loginRateLimiter.recordSuccess(emailKey);
		return issueSession(user);
	}

	@Override
	@Transactional(noRollbackFor = ApiException.class)
	public AuthSessionResponse refresh(RefreshRequest request) {
		return refresh(request, "unknown");
	}

	@Override
	@Transactional(noRollbackFor = ApiException.class)
	public AuthSessionResponse refresh(RefreshRequest request, String clientAddress) {
		String rateLimitKey = "refresh-ip:" + clientAddress;
		loginRateLimiter.check(rateLimitKey);
		Instant now = clock.instant();
		RefreshTokenEntity current = refreshTokenRepository.findByTokenHashForUpdate(hashToken(request.refreshToken()))
				.orElseGet(() -> null);
		if (current == null) {
			loginRateLimiter.recordFailure(rateLimitKey);
			throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN",
					"Token de renovação inválido ou expirado.");
		}
		if (!current.isActiveAt(now)) {
			if (current.isRevoked()) {
				refreshTokenRepository.findAllByUserIdForUpdate(current.getUserId())
						.forEach(token -> token.revoke(now));
			}
			loginRateLimiter.recordFailure(rateLimitKey);
			throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN",
					"Token de renovação inválido ou expirado.");
		}
		UserEntity user = userRepository.findByIdAndDeletedAtIsNull(current.getUserId())
				.orElseGet(() -> null);
		if (user == null) {
			loginRateLimiter.recordFailure(rateLimitKey);
			throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN",
					"Token de renovação inválido ou expirado.");
		}
		current.revoke(now);
		AuthSessionResponse session = issueSession(user);
		loginRateLimiter.recordSuccess(rateLimitKey);
		return session;
	}

	@Scheduled(fixedDelayString = "${app.security.refresh-cleanup-delay-ms:3600000}")
	@Transactional
	public void cleanupRefreshTokens() {
		Instant now = clock.instant();
		refreshTokenRepository.deleteByExpiresAtBefore(now);
		refreshTokenRepository.deleteByRevokedAtIsNotNull();
	}

	@Override
	@Transactional
	public void logout(RefreshRequest request) {
		refreshTokenRepository.findByTokenHashForUpdate(hashToken(request.refreshToken()))
				.filter(token -> token.isActiveAt(clock.instant()))
				.ifPresent(token -> token.revoke(clock.instant()));
	}

	private AuthSessionResponse issueSession(UserEntity user) {
		Instant now = clock.instant();
		byte[] randomToken = new byte[48];
		SECURE_RANDOM.nextBytes(randomToken);
		String rawRefreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomToken);
		RefreshTokenEntity refreshToken = new RefreshTokenEntity(
				user,
				hashToken(rawRefreshToken),
				now.plusSeconds(jwtService.getRefreshTokenValiditySeconds()),
				now);
		refreshTokenRepository.save(refreshToken);
		return new AuthSessionResponse(
				jwtService.createAccessToken(user.getId()),
				rawRefreshToken,
				"Bearer",
				jwtService.getAccessTokenValiditySeconds(),
				user.getId(),
				user.getRole(),
				user.getOnboardingStep(),
				user.isOnboardingCompleted());
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(java.util.Locale.ROOT);
	}

	private String hashToken(String token) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256")
					.digest(token.getBytes(StandardCharsets.UTF_8));
			return java.util.HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("Algoritmo SHA-256 indisponível.", exception);
		}
	}
}
