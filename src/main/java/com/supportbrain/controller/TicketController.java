package com.supportbrain.controller;

import com.supportbrain.dto.DraftRequest;
import com.supportbrain.dto.FeedbackRequest;
import com.supportbrain.dto.TicketDraftResponse;
import com.supportbrain.service.FeedbackService;
import com.supportbrain.service.SupportRagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Slf4j
public class TicketController {
    private final SupportRagService ragService;
    private final FeedbackService feedbackService;

    @PostMapping("/draft")
    public ResponseEntity<TicketDraftResponse> draftTicketResponse(
        @Valid @RequestBody DraftRequest request,
        @RequestHeader("X-Account-Id") UUID accountId) {

        log.info("Received draft request for account: {}", accountId);

        TicketDraftResponse draft = ragService.draft(
            request.getTicketBody(),
            request.getTicketId(),
            accountId);

        return ResponseEntity.ok(draft);
    }

    @PatchMapping("/{id}/feedback")
    public ResponseEntity<Void> submitFeedback(
        @PathVariable UUID id,
        @Valid @RequestBody FeedbackRequest request,
        @RequestHeader("X-Account-Id") UUID accountId) {

        log.info("Received feedback for draft: {} type: {}", id, request.getType());

        feedbackService.recordFeedback(id, request.getType(), request.getEditedText());

        return ResponseEntity.noContent().build();
    }
}
