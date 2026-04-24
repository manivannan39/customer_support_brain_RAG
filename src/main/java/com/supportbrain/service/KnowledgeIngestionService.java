package com.supportbrain.service;

import com.supportbrain.dto.IngestionResult;
import com.supportbrain.entity.KnowledgeChunk;
import com.supportbrain.enums.SourceType;
import com.supportbrain.repository.KnowledgeChunkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class KnowledgeIngestionService {
    private final EmbeddingModel embeddingModel;
    private final KnowledgeChunkRepository chunkRepository;
    private final ChunkingService chunkingService;
    private final TextExtractionService textExtractionService;

    private static final int CHUNK_SIZE = 400;
    private static final int CHUNK_OVERLAP = 60;

    @Transactional
    @Retryable(backoff = @org.springframework.retry.annotation.Backoff(delay = 2000))
    public IngestionResult ingestDocument(MultipartFile file, UUID accountId, SourceType type) throws IOException {
        log.info("Ingesting document: {} for account: {}", file.getOriginalFilename(), accountId);

        String text = textExtractionService.extractTextFromFile(file);
        List<String> chunks = chunkingService.chunkText(text, CHUNK_SIZE, CHUNK_OVERLAP);

        List<KnowledgeChunk> knowledgeChunks = chunks.stream()
            .map(chunk -> {
                float[] embedding = embeddingModel.embed(chunk);
                return KnowledgeChunk.builder()
                    .accountId(accountId)
                    .chunkText(chunk)
                    .embedding(embedding)
                    .sourceType(type.name())
                    .sourceFile(file.getOriginalFilename())
                    .usefulness(0)
                    .build();
            })
            .collect(Collectors.toList());

        chunkRepository.saveAll(knowledgeChunks);

        log.info("Ingested {} chunks from {}", chunks.size(), file.getOriginalFilename());

        return IngestionResult.builder()
            .chunkCount(chunks.size())
            .sourceType(type.name())
            .filename(file.getOriginalFilename())
            .build();
    }

    @Transactional
    @Retryable(backoff = @org.springframework.retry.annotation.Backoff(delay = 2000))
    public IngestionResult ingestTicketCsv(MultipartFile csv, UUID accountId) throws IOException {
        log.info("Ingesting ticket CSV for account: {}", accountId);

        List<KnowledgeChunk> chunks = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(csv.getInputStream()))) {
            String line;
            boolean headerSkipped = false;

            while ((line = reader.readLine()) != null) {
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }

                String[] parts = line.split(",", 2);
                if (parts.length == 2) {
                    String question = parts[0].trim();
                    String answer = parts[1].trim();
                    String combined = "Q: " + question + "\nA: " + answer;

                    float[] embedding = embeddingModel.embed(combined);
                    KnowledgeChunk chunk = KnowledgeChunk.builder()
                        .accountId(accountId)
                        .chunkText(combined)
                        .embedding(embedding)
                        .sourceType(SourceType.TICKET.name())
                        .sourceFile(csv.getOriginalFilename())
                        .usefulness(0)
                        .build();

                    chunks.add(chunk);
                }
            }
        }

        chunkRepository.saveAll(chunks);

        log.info("Ingested {} ticket pairs from CSV", chunks.size());

        return IngestionResult.builder()
            .chunkCount(chunks.size())
            .sourceType(SourceType.TICKET.name())
            .filename(csv.getOriginalFilename())
            .build();
    }
}
