package com.supportbrain.service;

import com.supportbrain.dto.SourceChunkResponse;
import com.supportbrain.dto.TicketDraftResponse;
import com.supportbrain.entity.AccountTone;
import com.supportbrain.entity.KnowledgeChunk;
import com.supportbrain.entity.TicketDraft;
import com.supportbrain.enums.Confidence;
import com.supportbrain.repository.AccountToneRepository;
import com.supportbrain.repository.KnowledgeChunkRepository;
import com.supportbrain.repository.TicketDraftRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SupportRagService {
    private final EmbeddingModel embeddingModel;
    private final KnowledgeChunkRepository chunkRepository;
    private final TicketDraftRepository draftRepository;
    private final AccountToneRepository toneRepository;
    private final ChatClient chatClient;

    private static final double HIGH_CONFIDENCE_THRESHOLD = 0.88;
    private static final double LOW_CONFIDENCE_THRESHOLD = 0.65;
    private static final int TOP_K = 5;

    @Transactional
    @Retryable(backoff = @org.springframework.retry.annotation.Backoff(delay = 2000))
    public TicketDraftResponse draft(String ticketBody, UUID ticketId, UUID accountId) {
        log.info("Drafting response for ticket: {} account: {}", ticketId, accountId);

        // Step 1: Embed the ticket body
        float[] ticketEmbedding = embeddingModel.embed(ticketBody);
        String embeddingJson = embeddingToJson(ticketEmbedding);

        // Step 2: Find top-K chunks using pgvector
        List<KnowledgeChunk> results = chunkRepository.findTopKByVectorSimilarity(
            embeddingJson, TOP_K, accountId);

        // Step 3: Calculate confidence from top match
        double topScore = 0.0;
        Confidence confidence = Confidence.LOW;

        if (!results.isEmpty()) {
            topScore = calculateSimilarity(results.get(0).getEmbedding(), ticketEmbedding);
            confidence = getConfidence(topScore);
        }

        // Step 4: If LOW confidence, escalate to human
        if (confidence == Confidence.LOW) {
            log.warn("Low confidence for ticket {}, escalating", ticketId);
            TicketDraft draft = TicketDraft.builder()
                .accountId(accountId)
                .ticketBody(ticketBody)
                .confidence(Confidence.LOW.name())
                .topScore(topScore)
                .build();
            draftRepository.save(draft);

            return TicketDraftResponse.builder()
                .ticketId(ticketId)
                .confidence(Confidence.LOW)
                .topScore(topScore)
                .escalated(true)
                .sources(List.of())
                .build();
        }

        // Step 5: Build context from chunks
        String context = results.stream()
            .map(KnowledgeChunk::getChunkText)
            .collect(Collectors.joining("\n---\n"));

        // Step 6: Get account tone configuration
        String tonePrompt = "You are a helpful support agent. Reply in a professional and concise tone.";
        Optional<AccountTone> tone = toneRepository.findById(accountId);
        if (tone.isPresent() && tone.get().getTonePrompt() != null) {
            tonePrompt = tone.get().getTonePrompt();
        }

        // Step 7: Call LLM to draft response
        String draftText = generateDraft(tonePrompt, context, ticketBody);

        // Step 8: Create response with sources
        List<SourceChunkResponse> sources = results.stream()
            .map(chunk -> SourceChunkResponse.builder()
                .chunkId(chunk.getId())
                .chunkText(chunk.getChunkText())
                .sourceType(chunk.getSourceType())
                .sourceFile(chunk.getSourceFile())
                .build())
            .collect(Collectors.toList());

        // Step 9: Save draft to database
        TicketDraft draft = TicketDraft.builder()
            .accountId(accountId)
            .ticketBody(ticketBody)
            .draftText(draftText)
            .confidence(confidence.name())
            .topScore(topScore)
            .tokensUsed(0)  // Would be populated by actual LLM call
            .build();
        draftRepository.save(draft);

        log.info("Draft created with confidence: {}", confidence);

        return TicketDraftResponse.builder()
            .ticketId(ticketId)
            .draftText(draftText)
            .confidence(confidence)
            .topScore(topScore)
            .sources(sources)
            .escalated(false)
            .build();
    }

    private String generateDraft(String tone, String context, String ticketBody) {
        try {
            return chatClient.prompt()
                .system(tone + "\n\nUse the following context to answer the customer question:\n" + context)
                .user(ticketBody)
                .call()
                .content();
        } catch (Exception e) {
            log.error("Error calling LLM", e);
            return "Thank you for your question. We're looking into this and will respond shortly.";
        }
    }

    private double calculateSimilarity(float[] vec1, float[] vec2) {
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < vec1.length; i++) {
            dotProduct += vec1[i] * vec2[i];
            norm1 += vec1[i] * vec1[i];
            norm2 += vec2[i] * vec2[i];
        }

        norm1 = Math.sqrt(norm1);
        norm2 = Math.sqrt(norm2);

        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }

        return dotProduct / (norm1 * norm2);
    }

    private Confidence getConfidence(double score) {
        if (score > HIGH_CONFIDENCE_THRESHOLD) {
            return Confidence.HIGH;
        } else if (score > LOW_CONFIDENCE_THRESHOLD) {
            return Confidence.MEDIUM;
        } else {
            return Confidence.LOW;
        }
    }

    private String embeddingToJson(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(embedding[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
