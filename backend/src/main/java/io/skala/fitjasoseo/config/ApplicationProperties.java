package io.skala.fitjasoseo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record ApplicationProperties(
        DataProperties data,
        RagProperties rag,
        PromptProperties prompts
) {

    public record DataProperties(String directory, boolean autoIngestOnStartup) {
    }

    public record RagProperties(int topK, double similarityThreshold, int chunkSize, int chunkOverlap) {
    }

    public record PromptProperties(String systemRole) {
    }
}
