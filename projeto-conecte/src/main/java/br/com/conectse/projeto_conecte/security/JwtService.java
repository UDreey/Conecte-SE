package br.com.conectse.projeto_conecte.security;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

	private final SecretKey signingKey;
	private final JwtProperties properties;
	private final Clock clock;

	public JwtService(JwtProperties properties, Clock clock) {
		this.properties = properties;
		this.clock = clock;
		this.signingKey = Keys.hmacShaKeyFor(decodeSecret(properties.secret()));
	}

	public String createAccessToken(UUID userId) {
		Instant issuedAt = clock.instant();
		return Jwts.builder()
				.subject(userId.toString())
				.claim("token_type", "access")
				.issuedAt(Date.from(issuedAt))
				.expiration(Date.from(issuedAt.plusSeconds(properties.accessTokenMinutes() * 60)))
				.signWith(signingKey)
				.compact();
	}

	public UUID parseAccessToken(String token) {
		Claims claims = Jwts.parser()
				.verifyWith(signingKey)
				.clock(() -> Date.from(clock.instant()))
				.build()
				.parseSignedClaims(token)
				.getPayload();
		if (!"access".equals(claims.get("token_type", String.class))) {
			throw new IllegalArgumentException("Tipo de token inválido.");
		}
		return UUID.fromString(claims.getSubject());
	}

	public long getAccessTokenValiditySeconds() {
		return properties.accessTokenMinutes() * 60;
	}

	public long getRefreshTokenValiditySeconds() {
		return properties.refreshTokenDays() * 24 * 60 * 60;
	}

	private byte[] decodeSecret(String secret) {
		if (secret == null || secret.isBlank()) {
			throw new IllegalArgumentException("JWT_SECRET deve ser definido.");
		}
		try {
			byte[] decoded = Decoders.BASE64.decode(secret);
			if (decoded.length >= 32) {
				return decoded;
			}
		} catch (io.jsonwebtoken.io.DecodingException exception) {
			// Usa o texto como chave quando não estiver em Base64.
		}
		byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
		if (raw.length < 32) {
			throw new IllegalArgumentException(
					"JWT_SECRET deve ter pelo menos 32 bytes (256 bits), em texto ou Base64.");
		}
		return raw;
	}
}
