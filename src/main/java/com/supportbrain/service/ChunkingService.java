package com.supportbrain.service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChunkingService {

    public List<String> chunkText(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return chunks;
        }

        // Split by sentences/newlines for better chunking
        String[] sentences = text.split("[.!?\\n]+");
        StringBuilder currentChunk = new StringBuilder();
        List<String> tempChunks = new ArrayList<>();

        // First pass: create initial chunks
        for (String sentence : sentences) {
            String trimmed = sentence.trim();
            if (trimmed.isEmpty()) continue;

            if (currentChunk.length() + trimmed.length() + 1 > chunkSize) {
                if (currentChunk.length() > 0) {
                    tempChunks.add(currentChunk.toString());
                    currentChunk = new StringBuilder();
                }
            }

            if (currentChunk.length() > 0) {
                currentChunk.append(". ");
            }
            currentChunk.append(trimmed);
        }

        if (currentChunk.length() > 0) {
            tempChunks.add(currentChunk.toString());
        }

        // Second pass: apply overlap
        for (int i = 0; i < tempChunks.size(); i++) {
            String chunk = tempChunks.get(i);

            if (i > 0 && overlap > 0) {
                String previous = tempChunks.get(i - 1);
                int overlapStart = Math.max(0, previous.length() - overlap);
                chunk = previous.substring(overlapStart) + " " + chunk;
            }

            chunks.add(chunk);
        }

        return chunks;
    }
}
