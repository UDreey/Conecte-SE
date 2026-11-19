package br.com.conectse.projeto_conecte.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.conectse.projeto_conecte.dto.auth.AuthSessionResponse;
import br.com.conectse.projeto_conecte.dto.auth.LoginRequest;
import br.com.conectse.projeto_conecte.dto.auth.RefreshRequest;
import br.com.conectse.projeto_conecte.dto.auth.RegisterRequest;
import br.com.conectse.projeto_conecte.service.AuthService;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	public ResponseEntity<AuthSessionResponse> register(
			@Valid @RequestBody RegisterRequest request, HttpServletRequest servletRequest) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(authService.register(request, servletRequest.getRemoteAddr()));
	}

	@PostMapping("/login")
	public AuthSessionResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
		return authService.login(request, servletRequest.getRemoteAddr());
	}

	@PostMapping("/refresh")
	public AuthSessionResponse refresh(
			@Valid @RequestBody RefreshRequest request, HttpServletRequest servletRequest) {
		return authService.refresh(request, servletRequest.getRemoteAddr());
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
		authService.logout(request);
		return ResponseEntity.noContent().build();
	}
}
