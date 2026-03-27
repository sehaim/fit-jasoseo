package io.skala.fitjasoseo.dto;

import java.util.List;

public record ConversationResponse(
        String conversationId,
        List<ConversationMessageResponse> messages
) {
}
