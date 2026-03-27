package io.skala.fitjasoseo.controller;

import io.skala.fitjasoseo.dto.DocumentUploadResponse;
import io.skala.fitjasoseo.service.DocumentStorageService;
import io.skala.fitjasoseo.service.IngestionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentStorageService documentStorageService;
    private final IngestionService ingestionService;

    public DocumentController(DocumentStorageService documentStorageService,
                              IngestionService ingestionService) {
        this.documentStorageService = documentStorageService;
        this.ingestionService = ingestionService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentUploadResponse upload(@RequestParam MultipartFile file,
                                         @RequestParam String category,
                                         @RequestParam(required = false) String company,
                                         @RequestParam(required = false) String job,
                                         @RequestParam(required = false) String question,
                                         @RequestParam(required = false) String type) {
        DocumentUploadResponse stored = documentStorageService.store(file, category, company, job, question, type);
        var ingestion = ingestionService.ingestAll(true);
        return new DocumentUploadResponse(
                stored.storedPath(),
                stored.metadataPath(),
                ingestion.files(),
                ingestion.chunks()
        );
    }
}
