package io.skala.fitjasoseo.controller;

import io.skala.fitjasoseo.dto.ConversationMessageResponse;
import io.skala.fitjasoseo.dto.ConversationResponse;
import io.skala.fitjasoseo.dto.ConversationSummaryResponse;
import io.skala.fitjasoseo.service.ConversationMemoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationMemoryService conversationMemoryService;

    public ConversationController(ConversationMemoryService conversationMemoryService) {
        this.conversationMemoryService = conversationMemoryService;
    }

    @GetMapping
    public List<ConversationSummaryResponse> listConversations(@RequestParam(defaultValue = "30") int limit) {
        return conversationMemoryService.listConversations(limit).stream()
                .map(summary -> new ConversationSummaryResponse(
                        summary.conversationId(),
                        summary.title(),
                        summary.updatedAt()
                ))
                .toList();
    }

    @org.springframework.web.bind.annotation.PostMapping
    public ConversationSummaryResponse createConversation() {
        String conversationId = conversationMemoryService.createConversation("새 대화");
        return new ConversationSummaryResponse(conversationId, "새 대화", java.time.OffsetDateTime.now());
    }

    @GetMapping("/{conversationId}")
    public ConversationResponse getConversation(@PathVariable String conversationId) {
        return new ConversationResponse(
                conversationId,
                conversationMemoryService.recentMessages(conversationId, 100).stream()
                        .map(message -> new ConversationMessageResponse(
                                message.role(),
                                message.content(),
                                message.createdAt()
                        ))
                        .toList()
        );
    }
}
