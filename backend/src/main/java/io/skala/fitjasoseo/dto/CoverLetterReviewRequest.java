package io.skala.fitjasoseo.dto;

import jakarta.validation.constraints.NotBlank;

public record CoverLetterReviewRequest(
        @NotBlank String company,
        @NotBlank String job,
        @NotBlank String question,
        @NotBlank String draft,
        String conversationId,
        String jobPostingText
) {
}
