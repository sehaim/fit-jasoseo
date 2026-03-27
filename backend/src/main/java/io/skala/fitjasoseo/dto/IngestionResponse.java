package io.skala.fitjasoseo.dto;

import java.util.List;

public record IngestionResponse(
        int files,
        int chunks,
        List<String> sources
) {
}
