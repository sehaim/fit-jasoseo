package io.skala.fitjasoseo.model;

import java.time.OffsetDateTime;

public record ConversationMessage(
        String conversationId,
        String role,
        String content,
        OffsetDateTime createdAt
) {
}
