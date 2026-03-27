package io.skala.fitjasoseo.service;

import io.skala.fitjasoseo.config.ApplicationProperties;
import io.skala.fitjasoseo.dto.CoverLetterDraftRequest;
import io.skala.fitjasoseo.dto.CoverLetterDraftResponse;
import io.skala.fitjasoseo.dto.CoverLetterReviewRequest;
import io.skala.fitjasoseo.dto.CoverLetterReviewResponse;
import io.skala.fitjasoseo.model.RetrievedContext;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class CoverLetterService {

    private final ChatClient chatClient;
    private final RetrievalService retrievalService;
    private final ApplicationProperties properties;
    private final ResourceLoader resourceLoader;
    private final ConversationMemoryService conversationMemoryService;

    public CoverLetterService(ChatClient.Builder chatClientBuilder,
                              RetrievalService retrievalService,
                              ApplicationProperties properties,
                              ResourceLoader resourceLoader,
                              ConversationMemoryService conversationMemoryService) {
        this.chatClient = chatClientBuilder.build();
        this.retrievalService = retrievalService;
        this.properties = properties;
        this.resourceLoader = resourceLoader;
        this.conversationMemoryService = conversationMemoryService;
    }

    public CoverLetterDraftResponse createDraft(CoverLetterDraftRequest request) {
        String conversationId = conversationMemoryService.resolveConversationId(request.conversationId());
        String conversationTitle = request.company() + " - " + request.job();
        conversationMemoryService.renameConversation(conversationId, conversationTitle);
        RetrievedContext retrievedContext = retrievalService.retrieveForDraft(
                request.company(),
                request.job(),
                request.question()
        );
        String recentConversation = conversationMemoryService.renderRecentConversation(conversationId, 12);
        String jobPosting = request.jobPostingText() == null ? "" : request.jobPostingText().trim();

        String content = chatClient.prompt()
                .system(loadPrompt("classpath:prompts/draft-system.txt"))
                .user(userSpec -> userSpec.text("""
                        지원 회사: {company}
                        지원 직무: {job}
                        자소서 문항: {question}
                        글자수 제한: {limit}
                        원하는 톤: {tone}
                        에이전트 역할: {systemRole}
                        최근 대화:
                        {conversation}

                        사용자가 제공한 채용 공고:
                        {jobPosting}

                        참고 자료:
                        {context}

                        출력 형식:
                        1. 초안
                        2. 사용 근거 요약 3개
                        3. 과장/근거부족 경고
                        """)
                        .param("company", request.company())
                        .param("job", request.job())
                        .param("question", request.question())
                        .param("limit", request.limit())
                        .param("tone", request.tone())
                        .param("systemRole", properties.prompts().systemRole())
                        .param("conversation", blankToFallback(recentConversation, "이전 대화 없음"))
                        .param("jobPosting", blankToFallback(jobPosting, "사용자 제공 채용 공고 없음"))
                        .param("context", retrievedContext.contextText()))
                .call()
                .content();

        conversationMemoryService.saveMessage(conversationId, "user",
                """
                회사: %s
                직무: %s
                문항: %s
                채용공고: %s
                """.formatted(request.company(), request.job(), request.question(), blankToFallback(jobPosting, "없음")));
        conversationMemoryService.saveMessage(conversationId, "assistant", content);

        List<String> warnings = new java.util.ArrayList<>(retrievedContext.warnings());
        warnings.add("최종 제출 전 수치, 기간, 역할을 원문과 다시 대조하세요.");

        return new CoverLetterDraftResponse(
                conversationId,
                content,
                retrievedContext.sources(),
                retrievedContext.evidenceSummary(),
                warnings
        );
    }

    public CoverLetterReviewResponse reviewDraft(CoverLetterReviewRequest request) {
        String conversationId = conversationMemoryService.resolveConversationId(request.conversationId());
        String conversationTitle = request.company() + " - " + request.job();
        conversationMemoryService.renameConversation(conversationId, conversationTitle);
        RetrievedContext retrievedContext = retrievalService.retrieveForDraft(
                request.company(),
                request.job(),
                request.question()
        );
        String recentConversation = conversationMemoryService.renderRecentConversation(conversationId, 12);
        String jobPosting = request.jobPostingText() == null ? "" : request.jobPostingText().trim();

        String content = chatClient.prompt()
                .system(loadPrompt("classpath:prompts/review-system.txt"))
                .user(userSpec -> userSpec.text("""
                        지원 회사: {company}
                        지원 직무: {job}
                        자소서 문항: {question}
                        최근 대화:
                        {conversation}

                        사용자가 제공한 채용 공고:
                        {jobPosting}

                        사용자 초안:
                        {draft}

                        참고 자료:
                        {context}

                        출력 형식:
                        1. 총평
                        2. 강점 3개
                        3. 위험 요소 3개
                        4. 개선 액션 3개
                        """)
                        .param("company", request.company())
                        .param("job", request.job())
                        .param("question", request.question())
                        .param("draft", request.draft())
                        .param("conversation", blankToFallback(recentConversation, "이전 대화 없음"))
                        .param("jobPosting", blankToFallback(jobPosting, "사용자 제공 채용 공고 없음"))
                        .param("context", retrievedContext.contextText()))
                .call()
                .content();

        conversationMemoryService.saveMessage(conversationId, "user",
                """
                첨삭 요청
                회사: %s
                직무: %s
                문항: %s
                초안: %s
                """.formatted(request.company(), request.job(), request.question(), request.draft()));
        conversationMemoryService.saveMessage(conversationId, "assistant", content);

        return new CoverLetterReviewResponse(
                conversationId,
                content,
                List.of("질문 의도와 맞는 경험만 쓰도록 강제함", "근거 문서 기반 첨삭", "회사/직무 맥락 반영"),
                List.of("문서에 없는 사실은 반영되지 않음", "근거가 부족한 수치는 직접 보강 필요"),
                List.of("핵심 경험 1개를 더 구체화", "성과 수치 근거 추가", "직무 연관성 문장 강화")
        );
    }

    private String loadPrompt(String location) {
        Resource resource = resourceLoader.getResource(location);
        try {
            return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
        catch (IOException ex) {
            throw new IllegalStateException("Failed to load prompt: " + location, ex);
        }
    }

    private String blankToFallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
