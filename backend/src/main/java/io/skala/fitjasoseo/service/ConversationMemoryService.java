package io.skala.fitjasoseo.service;

import io.skala.fitjasoseo.model.ConversationMessage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
public class ConversationMemoryService {

    private final JdbcTemplate jdbcTemplate;

    public ConversationMemoryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String resolveConversationId(String conversationId) {
        if (conversationId == null || conversationId.isBlank()) {
            return createConversation("새 대화");
        }
        ensureConversationExists(conversationId, "새 대화");
        return conversationId;
    }

    public String createConversation(String title) {
        String conversationId = UUID.randomUUID().toString();
        jdbcTemplate.update("""
                INSERT INTO conversation_session(conversation_id, title)
                VALUES (?, ?)
                """, conversationId, title);
        return conversationId;
    }

    public void renameConversation(String conversationId, String title) {
        jdbcTemplate.update("""
                UPDATE conversation_session
                SET title = ?, updated_at = CURRENT_TIMESTAMP
                WHERE conversation_id = ?
                """, title, conversationId);
    }

    public void ensureConversationExists(String conversationId, String title) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM conversation_session WHERE conversation_id = ?
                """, Integer.class, conversationId);
        if (count == null || count == 0) {
            jdbcTemplate.update("""
                    INSERT INTO conversation_session(conversation_id, title)
                    VALUES (?, ?)
                    """, conversationId, title);
        }
    }

    public void saveMessage(String conversationId, String role, String content) {
        ensureConversationExists(conversationId, "새 대화");
        jdbcTemplate.update("""
                INSERT INTO conversation_message(conversation_id, role, content)
                VALUES (?, ?, ?)
                """, conversationId, role, content);
        jdbcTemplate.update("""
                UPDATE conversation_session
                SET updated_at = CURRENT_TIMESTAMP
                WHERE conversation_id = ?
                """, conversationId);
    }

    public List<ConversationMessage> recentMessages(String conversationId, int limit) {
        if (conversationId == null || conversationId.isBlank()) {
            return List.of();
        }
        List<ConversationMessage> messages = jdbcTemplate.query("""
                SELECT conversation_id, role, content, created_at
                FROM conversation_message
                WHERE conversation_id = ?
                ORDER BY created_at DESC
                LIMIT ?
                """,
                (rs, rowNum) -> new ConversationMessage(
                        rs.getString("conversation_id"),
                        rs.getString("role"),
                        rs.getString("content"),
                        rs.getTimestamp("created_at").toInstant().atOffset(ZoneOffset.UTC)
                ),
                conversationId,
                limit
        );
        java.util.Collections.reverse(messages);
        return messages;
    }

    public String renderRecentConversation(String conversationId, int limit) {
        return recentMessages(conversationId, limit).stream()
                .map(message -> "%s: %s".formatted(message.role(), message.content()))
                .reduce((left, right) -> left + System.lineSeparator() + right)
                .orElse("");
    }

    public List<ConversationSummary> listConversations(int limit) {
        return jdbcTemplate.query("""
                SELECT conversation_id, title, updated_at
                FROM conversation_session
                ORDER BY updated_at DESC
                LIMIT ?
                """,
                (rs, rowNum) -> new ConversationSummary(
                        rs.getString("conversation_id"),
                        rs.getString("title"),
                        rs.getTimestamp("updated_at").toInstant().atOffset(ZoneOffset.UTC)
                ),
                limit
        );
    }

    public record ConversationSummary(String conversationId, String title, java.time.OffsetDateTime updatedAt) {
    }
}
