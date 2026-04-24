package com.supportbrain.controller;

import com.supportbrain.dto.IngestionResult;
import com.supportbrain.dto.ToneRequest;
import com.supportbrain.entity.AccountTone;
import com.supportbrain.entity.KnowledgeGap;
import com.supportbrain.enums.SourceType;
import com.supportbrain.repository.KnowledgeChunkRepository;
import com.supportbrain.repository.KnowledgeGapRepository;
import com.supportbrain.repository.AccountToneRepository;
import com.supportbrain.service.KnowledgeIngestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
@Slf4j
public class KnowledgeController {
    private final KnowledgeIngestionService ingestionService;
    private final KnowledgeChunkRepository chunkRepository;
    private final KnowledgeGapRepository gapRepository;
    private final AccountToneRepository toneRepository;

    @PostMapping("/upload")
    public ResponseEntity<IngestionResult> uploadDocument(
        @RequestParam("file") MultipartFile file,
        @RequestParam("sourceType") SourceType sourceType,
        @RequestHeader("X-Account-Id") UUID accountId) throws IOException {

        log.info("Uploading document: {} for account: {}", file.getOriginalFilename(), accountId);

        IngestionResult result = ingestionService.ingestDocument(file, accountId, sourceType);

        return ResponseEntity.ok(result);
    }

    @PostMapping("/upload-tickets")
    public ResponseEntity<IngestionResult> uploadTicketCsv(
        @RequestParam("file") MultipartFile file,
        @RequestHeader("X-Account-Id") UUID accountId) throws IOException {

        log.info("Uploading ticket CSV for account: {}", accountId);

        IngestionResult result = ingestionService.ingestTicketCsv(file, accountId);

        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<Long> getKnowledgeCount(
        @RequestHeader("X-Account-Id") UUID accountId) {

        long count = chunkRepository.findByAccountId(accountId).size();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/gaps")
    public ResponseEntity<List<KnowledgeGap>> getKnowledgeGaps(
        @RequestHeader("X-Account-Id") UUID accountId) {

        List<KnowledgeGap> gaps = gapRepository.findByAccountIdAndResolved(accountId, false);
        return ResponseEntity.ok(gaps);
    }

    @PatchMapping("/tone")
    public ResponseEntity<Void> setAccountTone(
        @Valid @RequestBody ToneRequest request,
        @RequestHeader("X-Account-Id") UUID accountId) {

        log.info("Setting tone for account: {}", accountId);

        AccountTone tone = AccountTone.builder()
            .accountId(accountId)
            .tonePrompt(request.getTonePrompt())
            .companyName(request.getCompanyName())
            .build();

        toneRepository.save(tone);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{chunkId}")
    public ResponseEntity<Void> deleteChunk(
        @PathVariable UUID chunkId,
        @RequestHeader("X-Account-Id") UUID accountId) {

        log.info("Deleting chunk: {} for account: {}", chunkId, accountId);

        chunkRepository.deleteById(chunkId);

        return ResponseEntity.noContent().build();
    }
}
