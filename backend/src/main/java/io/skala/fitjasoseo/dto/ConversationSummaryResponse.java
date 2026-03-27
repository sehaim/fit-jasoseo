package io.skala.fitjasoseo.dto;

import java.time.OffsetDateTime;

public record ConversationSummaryResponse(
        String conversationId,
        String title,
        OffsetDateTime updatedAt
) {
}
