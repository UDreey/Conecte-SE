package br.edu.uninassau.conectese.service;

import br.edu.uninassau.conectese.dto.auth.AuthSessionResponse;
import br.edu.uninassau.conectese.dto.auth.LoginRequest;
import br.edu.uninassau.conectese.dto.auth.RefreshRequest;
import br.edu.uninassau.conectese.dto.auth.RegisterRequest;

public interface AuthService {

	AuthSessionResponse register(RegisterRequest request);

	AuthSessionResponse login(LoginRequest request, String clientAddress);

	AuthSessionResponse refresh(RefreshRequest request);

	void logout(RefreshRequest request);
}
