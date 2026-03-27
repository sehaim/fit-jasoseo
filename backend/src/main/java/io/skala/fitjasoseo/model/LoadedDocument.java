package io.skala.fitjasoseo.model;

import java.util.Map;

public record LoadedDocument(
        String source,
        String content,
        Map<String, Object> metadata
) {
}
