package io.skala.fitjasoseo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CoverLetterDraftRequest(
        @NotBlank String company,
        @NotBlank String job,
        @NotBlank String question,
        @Min(200) @Max(3000) int limit,
        @NotBlank String tone,
        String conversationId,
        String jobPostingText
) {
}
