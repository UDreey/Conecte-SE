package br.com.conectse.projeto_conecte.service;

import java.util.UUID;

import br.com.conectse.projeto_conecte.dto.profile.MeResponse;
import br.com.conectse.projeto_conecte.dto.profile.NeedsStepRequest;
import br.com.conectse.projeto_conecte.dto.profile.ProfileStepRequest;
import br.com.conectse.projeto_conecte.dto.profile.SkillsStepRequest;

public interface OnboardingService {

	MeResponse getMe(UUID userId);

	MeResponse updateProfile(UUID userId, ProfileStepRequest request);

	MeResponse updateSkills(UUID userId, SkillsStepRequest request);

	MeResponse updateNeeds(UUID userId, NeedsStepRequest request);

	void deleteAccount(UUID userId);

	MeResponse uploadPhoto(UUID userId, byte[] content, String originalFilename);
}
