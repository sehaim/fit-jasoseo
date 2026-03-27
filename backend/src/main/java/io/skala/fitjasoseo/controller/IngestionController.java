package io.skala.fitjasoseo.controller;

import io.skala.fitjasoseo.dto.IngestionResponse;
import io.skala.fitjasoseo.service.IngestionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ingestion")
public class IngestionController {

    private final IngestionService ingestionService;

    public IngestionController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping
    public IngestionResponse ingest(@RequestParam(defaultValue = "false") boolean purgeExisting) {
        return ingestionService.ingestAll(purgeExisting);
    }
}
