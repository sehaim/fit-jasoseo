package io.skala.fitjasoseo.dto;

import java.time.OffsetDateTime;

public record ConversationMessageResponse(
        String role,
        String content,
        OffsetDateTime createdAt
) {
}
