package br.com.conectse.projeto_conecte.dto.ai;

import java.util.List;

public record CompatibilityExplanationResponse(int compatibility, List<String> commonInterests, String explanation) {
}
