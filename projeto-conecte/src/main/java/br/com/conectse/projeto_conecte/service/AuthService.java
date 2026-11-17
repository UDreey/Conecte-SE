package br.com.conectse.projeto_conecte.service;

import br.com.conectse.projeto_conecte.dto.auth.AuthSessionResponse;
import br.com.conectse.projeto_conecte.dto.auth.LoginRequest;
import br.com.conectse.projeto_conecte.dto.auth.RefreshRequest;
import br.com.conectse.projeto_conecte.dto.auth.RegisterRequest;

public interface AuthService {

	AuthSessionResponse register(RegisterRequest request);

	AuthSessionResponse login(LoginRequest request, String clientAddress);

	AuthSessionResponse refresh(RefreshRequest request);

	void logout(RefreshRequest request);
}
