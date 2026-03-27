package io.skala.fitjasoseo.dto;

import java.util.List;

public record CoverLetterReviewResponse(
        String conversationId,
        String review,
        List<String> strengths,
        List<String> risks,
        List<String> improvementActions
) {
}
