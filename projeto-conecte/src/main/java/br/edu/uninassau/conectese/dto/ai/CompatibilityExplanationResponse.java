package br.edu.uninassau.conectese.dto.ai;

import java.util.List;

public record CompatibilityExplanationResponse(int compatibility, List<String> commonInterests, String explanation) {
}
