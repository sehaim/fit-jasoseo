package io.skala.fitjasoseo.service;

import io.skala.fitjasoseo.config.ApplicationProperties;
import io.skala.fitjasoseo.model.RetrievedContext;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RetrievalService {

    private final VectorStore vectorStore;
    private final ApplicationProperties properties;

    public RetrievalService(VectorStore vectorStore, ApplicationProperties properties) {
        this.vectorStore = vectorStore;
        this.properties = properties;
    }

    public RetrievedContext retrieveForDraft(String company, String job, String question) {
        String query = String.format("company: %s, job: %s, question: %s", company, job, question);
        List<Document> retrieved = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(properties.rag().topK())
                        .similarityThreshold(properties.rag().similarityThreshold())
                        .build()
        );

        List<Document> filtered = filterByMetadata(retrieved, company, job);
        List<Document> documents = filtered.isEmpty() ? retrieved : filtered;

        Set<String> sources = new LinkedHashSet<>();
        List<String> evidence = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        if (documents.isEmpty()) {
            warnings.add("질문과 유사한 문서를 찾지 못했습니다.");
        }
        String contextText = documents.stream()
                .map(document -> {
                    String source = String.valueOf(document.getMetadata().getOrDefault("source", "unknown"));
                    sources.add(source);
                    evidence.add(source + ": " + summarize(document.getText()));
                    return "[Source: " + source + "]\n" + document.getText();
                })
                .collect(Collectors.joining("\n\n"));

        return new RetrievedContext(documents, contextText, new ArrayList<>(sources), evidence, warnings);
    }

    private List<Document> filterByMetadata(List<Document> documents, String company, String job) {
        String loweredCompany = company.toLowerCase(Locale.ROOT);
        String loweredJob = job.toLowerCase(Locale.ROOT);
        return documents.stream()
                .filter(document -> matches(document, loweredCompany, loweredJob))
                .toList();
    }

    private boolean matches(Document document, String company, String job) {
        String metadataCompany = String.valueOf(document.getMetadata().getOrDefault("company", "")).toLowerCase(Locale.ROOT);
        String metadataJob = String.valueOf(document.getMetadata().getOrDefault("job", "")).toLowerCase(Locale.ROOT);
        boolean companyMatches = metadataCompany.isBlank() || metadataCompany.contains(company);
        boolean jobMatches = metadataJob.isBlank() || metadataJob.contains(job);
        return companyMatches && jobMatches;
    }

    private String summarize(String text) {
        String collapsed = text.replaceAll("\\s+", " ").trim();
        return collapsed.length() <= 110 ? collapsed : collapsed.substring(0, 110) + "...";
    }
}
