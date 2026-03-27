package io.skala.fitjasoseo.controller;

import io.skala.fitjasoseo.dto.CoverLetterDraftRequest;
import io.skala.fitjasoseo.dto.CoverLetterDraftResponse;
import io.skala.fitjasoseo.dto.CoverLetterReviewRequest;
import io.skala.fitjasoseo.dto.CoverLetterReviewResponse;
import io.skala.fitjasoseo.service.CoverLetterService;
import io.skala.fitjasoseo.service.UploadedTextExtractor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/cover-letter")
public class CoverLetterController {

    private final CoverLetterService coverLetterService;
    private final UploadedTextExtractor uploadedTextExtractor;

    public CoverLetterController(CoverLetterService coverLetterService,
                                 UploadedTextExtractor uploadedTextExtractor) {
        this.coverLetterService = coverLetterService;
        this.uploadedTextExtractor = uploadedTextExtractor;
    }

    @PostMapping("/draft")
    public CoverLetterDraftResponse draft(@Valid @RequestBody CoverLetterDraftRequest request) {
        return coverLetterService.createDraft(request);
    }

    @PostMapping(value = "/draft", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CoverLetterDraftResponse draftMultipart(@RequestParam @NotBlank String company,
                                                   @RequestParam @NotBlank String job,
                                                   @RequestParam @NotBlank String question,
                                                   @RequestParam @Min(200) @Max(3000) int limit,
                                                   @RequestParam @NotBlank String tone,
                                                   @RequestParam(required = false) String conversationId,
                                                   @RequestParam(required = false) String jobPostingText,
                                                   @RequestParam(required = false) MultipartFile jobPostingFile) {
        String mergedJobPosting = mergeJobPosting(jobPostingText, jobPostingFile);
        return coverLetterService.createDraft(new CoverLetterDraftRequest(
                company,
                job,
                question,
                limit,
                tone,
                conversationId,
                mergedJobPosting
        ));
    }

    @PostMapping("/review")
    public CoverLetterReviewResponse review(@Valid @RequestBody CoverLetterReviewRequest request) {
        return coverLetterService.reviewDraft(request);
    }

    @PostMapping(value = "/review", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CoverLetterReviewResponse reviewMultipart(@RequestParam @NotBlank String company,
                                                     @RequestParam @NotBlank String job,
                                                     @RequestParam @NotBlank String question,
                                                     @RequestParam @NotBlank String draft,
                                                     @RequestParam(required = false) String conversationId,
                                                     @RequestParam(required = false) String jobPostingText,
                                                     @RequestParam(required = false) MultipartFile jobPostingFile) {
        String mergedJobPosting = mergeJobPosting(jobPostingText, jobPostingFile);
        return coverLetterService.reviewDraft(new CoverLetterReviewRequest(
                company,
                job,
                question,
                draft,
                conversationId,
                mergedJobPosting
        ));
    }

    private String mergeJobPosting(String jobPostingText, MultipartFile jobPostingFile) {
        String fileText = uploadedTextExtractor.extract(jobPostingFile);
        if (jobPostingText == null || jobPostingText.isBlank()) {
            return fileText;
        }
        if (fileText.isBlank()) {
            return jobPostingText;
        }
        return jobPostingText + System.lineSeparator() + System.lineSeparator() + fileText;
    }
}
