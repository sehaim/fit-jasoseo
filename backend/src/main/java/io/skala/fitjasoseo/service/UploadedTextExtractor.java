package io.skala.fitjasoseo.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class UploadedTextExtractor {

    public String extract(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "";
        }

        String fileName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        try {
            if (fileName.endsWith(".pdf")) {
                try (PDDocument document = Loader.loadPDF(file.getBytes())) {
                    return new PDFTextStripper().getText(document).trim();
                }
            }
            return new String(file.getBytes(), StandardCharsets.UTF_8).trim();
        }
        catch (IOException ex) {
            throw new IllegalStateException("업로드 파일 텍스트 추출에 실패했습니다: " + file.getOriginalFilename(), ex);
        }
    }
}
