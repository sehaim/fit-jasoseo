package io.skala.fitjasoseo.service;

import io.skala.fitjasoseo.config.ApplicationProperties;
import io.skala.fitjasoseo.dto.IngestionResponse;
import io.skala.fitjasoseo.model.LoadedDocument;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class IngestionService {

    private final FileDocumentLoader fileDocumentLoader;
    private final VectorStore vectorStore;
    private final ApplicationProperties properties;
    private final JdbcTemplate jdbcTemplate;

    public IngestionService(FileDocumentLoader fileDocumentLoader,
                            VectorStore vectorStore,
                            ApplicationProperties properties,
                            JdbcTemplate jdbcTemplate) {
        this.fileDocumentLoader = fileDocumentLoader;
        this.vectorStore = vectorStore;
        this.properties = properties;
        this.jdbcTemplate = jdbcTemplate;
    }

    public IngestionResponse ingestAll(boolean purgeExisting) {
        List<LoadedDocument> loadedDocuments = fileDocumentLoader.loadAll();
        List<Document> chunkedDocuments = new ArrayList<>();
        for (LoadedDocument loadedDocument : loadedDocuments) {
            chunkedDocuments.addAll(split(loadedDocument));
        }

        if (purgeExisting) {
            jdbcTemplate.execute("TRUNCATE TABLE vector_store RESTART IDENTITY");
        }
        if (!chunkedDocuments.isEmpty()) {
            vectorStore.add(chunkedDocuments);
        }

        return new IngestionResponse(
                loadedDocuments.size(),
                chunkedDocuments.size(),
                loadedDocuments.stream().map(LoadedDocument::source).toList()
        );
    }

    private List<Document> split(LoadedDocument loadedDocument) {
        int chunkSize = properties.rag().chunkSize();
        int overlap = properties.rag().chunkOverlap();
        String content = loadedDocument.content();

        if (content.length() <= chunkSize) {
            return List.of(new Document(content, withChunkMetadata(loadedDocument.metadata(), 0)));
        }

        List<Document> chunks = new ArrayList<>();
        int start = 0;
        int index = 0;
        while (start < content.length()) {
            int end = Math.min(start + chunkSize, content.length());
            String chunk = content.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(new Document(chunk, withChunkMetadata(loadedDocument.metadata(), index++)));
            }
            if (end == content.length()) {
                break;
            }
            start = Math.max(end - overlap, start + 1);
        }
        return chunks;
    }

    private Map<String, Object> withChunkMetadata(Map<String, Object> metadata, int index) {
        Map<String, Object> chunkMetadata = new java.util.LinkedHashMap<>(metadata);
        chunkMetadata.put("chunkIndex", index);
        return chunkMetadata;
    }
}
