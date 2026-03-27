package io.skala.fitjasoseo.service;

import io.skala.fitjasoseo.config.ApplicationProperties;
import io.skala.fitjasoseo.model.LoadedDocument;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Component
public class FileDocumentLoader {

    private static final String FRONT_MATTER_DELIMITER = "---";
    private final ApplicationProperties properties;

    public FileDocumentLoader(ApplicationProperties properties) {
        this.properties = properties;
    }

    public List<LoadedDocument> loadAll() {
        Path root = Path.of(properties.data().directory());
        if (Files.notExists(root)) {
            return List.of();
        }

        try (Stream<Path> stream = Files.walk(root)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(this::isSupported)
                    .map(root::relativize)
                    .map(path -> read(root, path))
                    .toList();
        }
        catch (IOException ex) {
            throw new IllegalStateException("Failed to scan data directory: " + root, ex);
        }
    }

    private boolean isSupported(Path path) {
        String fileName = path.getFileName().toString().toLowerCase();
        return (fileName.endsWith(".md") || fileName.endsWith(".txt") || fileName.endsWith(".pdf"))
                && !fileName.endsWith(".meta");
    }

    private LoadedDocument read(Path root, Path relativePath) {
        Path absolutePath = root.resolve(relativePath);
        try {
            String raw = readContent(absolutePath);
            FrontMatter frontMatter = relativePath.toString().toLowerCase().endsWith(".pdf")
                    ? new FrontMatter(Map.of(), raw)
                    : extractFrontMatter(raw);
            Map<String, Object> metadata = new LinkedHashMap<>(frontMatter.metadata());
            metadata.putAll(readSidecarMetadata(absolutePath));
            metadata.putIfAbsent("source", relativePath.toString());
            metadata.putIfAbsent("category", topLevel(relativePath));
            return new LoadedDocument(relativePath.toString(), frontMatter.content().trim(), metadata);
        }
        catch (IOException ex) {
            throw new IllegalStateException("Failed to read document: " + absolutePath, ex);
        }
    }

    private String topLevel(Path path) {
        return path.getNameCount() > 1 ? path.getName(0).toString() : "general";
    }

    private String readContent(Path path) throws IOException {
        String fileName = path.getFileName().toString().toLowerCase();
        if (fileName.endsWith(".pdf")) {
            try (PDDocument document = Loader.loadPDF(path.toFile())) {
                return new PDFTextStripper().getText(document);
            }
        }
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    private Map<String, Object> readSidecarMetadata(Path sourceFile) throws IOException {
        Path sidecar = Path.of(sourceFile.toString() + ".meta");
        if (Files.notExists(sidecar)) {
            return Map.of();
        }
        Map<String, Object> metadata = new LinkedHashMap<>();
        for (String line : Files.readAllLines(sidecar, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            int separator = trimmed.indexOf(':');
            if (separator < 0) {
                continue;
            }
            metadata.put(trimmed.substring(0, separator).trim(), trimmed.substring(separator + 1).trim());
        }
        return metadata;
    }

    private FrontMatter extractFrontMatter(String raw) {
        if (!raw.startsWith(FRONT_MATTER_DELIMITER)) {
            return new FrontMatter(Map.of(), raw);
        }

        List<String> lines = raw.lines().toList();
        List<String> metadataLines = new ArrayList<>();
        int closingIndex = -1;
        for (int i = 1; i < lines.size(); i++) {
            if (FRONT_MATTER_DELIMITER.equals(lines.get(i).trim())) {
                closingIndex = i;
                break;
            }
            metadataLines.add(lines.get(i));
        }

        if (closingIndex == -1) {
            return new FrontMatter(Map.of(), raw);
        }

        Map<String, Object> metadata = new LinkedHashMap<>();
        for (String line : metadataLines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            int separator = trimmed.indexOf(':');
            if (separator < 0) {
                continue;
            }
            String key = trimmed.substring(0, separator).trim();
            String value = trimmed.substring(separator + 1).trim();
            metadata.put(key, value);
        }

        String content = String.join(System.lineSeparator(), lines.subList(closingIndex + 1, lines.size()));
        return new FrontMatter(metadata, content);
    }

    private record FrontMatter(Map<String, Object> metadata, String content) {
    }
}
