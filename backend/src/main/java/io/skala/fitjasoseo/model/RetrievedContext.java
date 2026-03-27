package io.skala.fitjasoseo.model;

import org.springframework.ai.document.Document;

import java.util.List;

public record RetrievedContext(
        List<Document> documents,
        String contextText,
        List<String> sources,
        List<String> evidenceSummary,
        List<String> warnings
) {
}
