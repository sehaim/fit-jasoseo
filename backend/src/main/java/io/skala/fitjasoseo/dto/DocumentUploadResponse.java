package io.skala.fitjasoseo.dto;

public record DocumentUploadResponse(
        String storedPath,
        String metadataPath,
        int ingestedFiles,
        int ingestedChunks
) {
}
