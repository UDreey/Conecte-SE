package br.com.conectse.projeto_conecte.security;

import java.io.IOException;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import br.com.conectse.projeto_conecte.repository.UserRepository;
import java.time.Instant;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final UserRepository userRepository;
	private final JwtAuthenticationEntryPoint authenticationEntryPoint;

	public JwtAuthenticationFilter(
			JwtService jwtService,
			UserRepository userRepository,
			JwtAuthenticationEntryPoint authenticationEntryPoint) {
		this.jwtService = jwtService;
		this.userRepository = userRepository;
		this.authenticationEntryPoint = authenticationEntryPoint;
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String authorization = request.getHeader("Authorization");
		if (authorization == null || !authorization.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		try {
			String token = authorization.substring(7).trim();
			if (token.isEmpty()) {
				throw new IllegalArgumentException("Token vazio.");
			}
			var userId = jwtService.parseAccessToken(token);
			var user = userRepository.findByIdAndDeletedAtIsNull(userId).orElseThrow(
					() -> new IllegalArgumentException("Usuário não encontrado."));
			var principal = new AuthenticatedUser(user.getId(), user.getEmail(), user.getPasswordHash());
			if (user.getLastSeenAt() == null
					|| user.getLastSeenAt().isBefore(java.time.Clock.systemUTC().instant().minusSeconds(300))) {
				user.markSeen(java.time.Clock.systemUTC().instant());
				userRepository.save(user);
			}
			var authentication = new UsernamePasswordAuthenticationToken(
					principal, null, principal.getAuthorities());
			authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
			SecurityContextHolder.getContext().setAuthentication(authentication);
		} catch (JwtException | IllegalArgumentException exception) {
			SecurityContextHolder.clearContext();
			authenticationEntryPoint.commence(request, response,
					new org.springframework.security.authentication.BadCredentialsException(
							"Token inválido.", exception));
			return;
		}

		filterChain.doFilter(request, response);
	}
}
