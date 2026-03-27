package io.skala.fitjasoseo.mcp;

import io.skala.fitjasoseo.dto.CoverLetterDraftRequest;
import io.skala.fitjasoseo.dto.CoverLetterDraftResponse;
import io.skala.fitjasoseo.dto.CoverLetterReviewRequest;
import io.skala.fitjasoseo.dto.CoverLetterReviewResponse;
import io.skala.fitjasoseo.model.LoadedDocument;
import io.skala.fitjasoseo.service.ConversationMemoryService;
import io.skala.fitjasoseo.service.CoverLetterService;
import io.skala.fitjasoseo.service.FileDocumentLoader;
import io.skala.fitjasoseo.service.RetrievalService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CoverLetterMcpTools {

    private final ObjectProvider<CoverLetterService> coverLetterServiceProvider;
    private final ConversationMemoryService conversationMemoryService;
    private final FileDocumentLoader fileDocumentLoader;
    private final RetrievalService retrievalService;

    public CoverLetterMcpTools(ObjectProvider<CoverLetterService> coverLetterServiceProvider,
                               ConversationMemoryService conversationMemoryService,
                               FileDocumentLoader fileDocumentLoader,
                               RetrievalService retrievalService) {
        this.coverLetterServiceProvider = coverLetterServiceProvider;
        this.conversationMemoryService = conversationMemoryService;
        this.fileDocumentLoader = fileDocumentLoader;
        this.retrievalService = retrievalService;
    }

    @Tool(name = "generate_cover_letter_draft",
            description = "사용자의 이력서, 포트폴리오, 이전 자소서, 채용공고를 바탕으로 자소서 초안을 생성한다.")
    public McpDraftResult generateCoverLetterDraft(
            @ToolParam(description = "지원 회사명") String company,
            @ToolParam(description = "지원 직무명") String job,
            @ToolParam(description = "자소서 문항") String question,
            @ToolParam(description = "글자 수 제한") Integer limit,
            @ToolParam(description = "원하는 문체 또는 톤") String tone,
            @ToolParam(description = "선택적인 채용공고 텍스트", required = false) String jobPostingText,
            @ToolParam(description = "이전 대화를 이어갈 conversationId. 없으면 새 대화 생성", required = false) String conversationId) {

        CoverLetterDraftResponse response = coverLetterServiceProvider.getObject().createDraft(new CoverLetterDraftRequest(
                company,
                job,
                question,
                limit == null ? 800 : limit,
                tone == null || tone.isBlank() ? "담백하고 구체적" : tone,
                conversationId,
                jobPostingText
        ));

        return new McpDraftResult(
                response.conversationId(),
                response.draft(),
                response.usedSources(),
                response.evidenceSummary(),
                response.warnings()
        );
    }

    @Tool(name = "review_cover_letter_draft",
            description = "기존 자소서 초안을 사용자 문서와 문항 기준으로 첨삭한다.")
    public McpReviewResult reviewCoverLetterDraft(
            @ToolParam(description = "지원 회사명") String company,
            @ToolParam(description = "지원 직무명") String job,
            @ToolParam(description = "자소서 문항") String question,
            @ToolParam(description = "첨삭할 초안") String draft,
            @ToolParam(description = "선택적인 채용공고 텍스트", required = false) String jobPostingText,
            @ToolParam(description = "이전 대화를 이어갈 conversationId. 없으면 새 대화 생성", required = false) String conversationId) {

        CoverLetterReviewResponse response = coverLetterServiceProvider.getObject().reviewDraft(new CoverLetterReviewRequest(
                company,
                job,
                question,
                draft,
                conversationId,
                jobPostingText
        ));

        return new McpReviewResult(
                response.conversationId(),
                response.review(),
                response.strengths(),
                response.risks(),
                response.improvementActions()
        );
    }

    @Tool(name = "list_conversations",
            description = "저장된 대화 목록을 최신순으로 조회한다.")
    public List<McpConversationSummary> listConversations(
            @ToolParam(description = "가져올 대화 개수", required = false) Integer limit) {
        int size = limit == null ? 20 : limit;
        return conversationMemoryService.listConversations(size).stream()
                .map(summary -> new McpConversationSummary(
                        summary.conversationId(),
                        summary.title(),
                        summary.updatedAt().toString()
                ))
                .toList();
    }

    @Tool(name = "get_conversation_messages",
            description = "특정 대화의 최근 메시지를 조회한다.")
    public List<McpConversationMessage> getConversationMessages(
            @ToolParam(description = "조회할 conversationId") String conversationId,
            @ToolParam(description = "가져올 메시지 수", required = false) Integer limit) {
        int size = limit == null ? 50 : limit;
        return conversationMemoryService.recentMessages(conversationId, size).stream()
                .map(message -> new McpConversationMessage(
                        message.role(),
                        message.content(),
                        message.createdAt().toString()
                ))
                .toList();
    }

    @Tool(name = "list_user_documents",
            description = "현재 RAG 대상으로 적재 가능한 사용자 문서 목록을 조회한다.")
    public List<McpDocumentSummary> listUserDocuments() {
        return fileDocumentLoader.loadAll().stream()
                .map(document -> new McpDocumentSummary(
                        document.source(),
                        String.valueOf(document.metadata().getOrDefault("category", "")),
                        String.valueOf(document.metadata().getOrDefault("type", "")),
                        abbreviate(document.content())
                ))
                .toList();
    }

    @Tool(name = "search_document_context",
            description = "회사, 직무, 문항을 기준으로 RAG 검색 컨텍스트를 미리 확인한다.")
    public McpSearchResult searchDocumentContext(
            @ToolParam(description = "지원 회사명") String company,
            @ToolParam(description = "지원 직무명") String job,
            @ToolParam(description = "자소서 문항") String question) {
        var result = retrievalService.retrieveForDraft(company, job, question);
        return new McpSearchResult(result.sources(), result.evidenceSummary(), result.warnings());
    }

    private String abbreviate(String content) {
        String collapsed = content == null ? "" : content.replaceAll("\\s+", " ").trim();
        return collapsed.length() <= 180 ? collapsed : collapsed.substring(0, 180) + "...";
    }

    public record McpDraftResult(
            String conversationId,
            String draft,
            List<String> usedSources,
            List<String> evidenceSummary,
            List<String> warnings
    ) {
    }

    public record McpReviewResult(
            String conversationId,
            String review,
            List<String> strengths,
            List<String> risks,
            List<String> improvementActions
    ) {
    }

    public record McpConversationSummary(
            String conversationId,
            String title,
            String updatedAt
    ) {
    }

    public record McpConversationMessage(
            String role,
            String content,
            String createdAt
    ) {
    }

    public record McpDocumentSummary(
            String source,
            String category,
            String type,
            String preview
    ) {
    }

    public record McpSearchResult(
            List<String> sources,
            List<String> evidenceSummary,
            List<String> warnings
    ) {
    }
}
