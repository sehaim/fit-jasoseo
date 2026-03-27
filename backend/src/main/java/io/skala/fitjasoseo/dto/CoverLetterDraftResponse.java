package io.skala.fitjasoseo.dto;

import java.util.List;

public record CoverLetterDraftResponse(
        String conversationId,
        String draft,
        List<String> usedSources,
        List<String> evidenceSummary,
        List<String> warnings
) {
}
