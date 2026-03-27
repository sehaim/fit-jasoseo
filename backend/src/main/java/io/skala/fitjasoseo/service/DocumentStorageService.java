package io.skala.fitjasoseo.service;

import io.skala.fitjasoseo.config.ApplicationProperties;
import io.skala.fitjasoseo.dto.DocumentUploadResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentStorageService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final ApplicationProperties properties;

    public DocumentStorageService(ApplicationProperties properties) {
        this.properties = properties;
    }

    public DocumentUploadResponse store(MultipartFile file,
                                        String category,
                                        String company,
                                        String job,
                                        String question,
                                        String type) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("업로드 파일이 비어 있습니다.");
        }

        Path root = Path.of(properties.data().directory());
        Path directory = root.resolve(normalizeSegment(category));
        try {
            Files.createDirectories(directory);
            String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "upload.bin" : file.getOriginalFilename());
            String fileName = FORMATTER.format(LocalDateTime.now()) + "-" + originalName;
            Path storedFile = directory.resolve(fileName);
            file.transferTo(storedFile);

            List<String> metadataLines = new ArrayList<>();
            metadataLines.add("type: " + blankSafe(type));
            metadataLines.add("company: " + blankSafe(company));
            metadataLines.add("job: " + blankSafe(job));
            metadataLines.add("question: " + blankSafe(question));
            metadataLines.add("category: " + normalizeSegment(category));
            Path metadataPath = directory.resolve(fileName + ".meta");
            Files.writeString(metadataPath, String.join(System.lineSeparator(), metadataLines), StandardCharsets.UTF_8);

            return new DocumentUploadResponse(storedFile.toString(), metadataPath.toString(), 0, 0);
        }
        catch (IOException ex) {
            throw new IllegalStateException("파일 저장에 실패했습니다.", ex);
        }
    }

    private String normalizeSegment(String value) {
        String normalized = (value == null || value.isBlank()) ? "uploads" : value.trim().toLowerCase();
        return normalized.replaceAll("[^a-z0-9._-]", "-");
    }

    private String blankSafe(String value) {
        return value == null ? "" : value.trim();
    }
}
