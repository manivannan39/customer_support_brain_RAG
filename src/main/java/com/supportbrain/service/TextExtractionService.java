package com.supportbrain.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Service
public class TextExtractionService {
    private final Tika tika = new Tika();

    public String extractTextFromFile(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";

        if (filename.endsWith(".pdf") || filename.endsWith(".docx") || filename.endsWith(".doc")) {
            return tika.parseToString(file.getInputStream());
        } else if (filename.endsWith(".txt") || filename.endsWith(".md")) {
            return new String(file.getBytes());
        } else {
            throw new IllegalArgumentException("Unsupported file type: " + filename);
        }
    }
}
