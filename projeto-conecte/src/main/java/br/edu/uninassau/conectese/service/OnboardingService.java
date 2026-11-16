package br.edu.uninassau.conectese.service;

import java.util.UUID;

import br.edu.uninassau.conectese.dto.profile.MeResponse;
import br.edu.uninassau.conectese.dto.profile.NeedsStepRequest;
import br.edu.uninassau.conectese.dto.profile.ProfileStepRequest;
import br.edu.uninassau.conectese.dto.profile.SkillsStepRequest;

public interface OnboardingService {

	MeResponse getMe(UUID userId);

	MeResponse updateProfile(UUID userId, ProfileStepRequest request);

	MeResponse updateSkills(UUID userId, SkillsStepRequest request);

	MeResponse updateNeeds(UUID userId, NeedsStepRequest request);
}
